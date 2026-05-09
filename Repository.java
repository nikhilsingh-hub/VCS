package VersionControlSystem;

import java.util.*;

public class Repository {
    private Index index;
    private ObjectStore objectStore;
    private String head;
    private String currBranch;
    private Map<String, String> branch_commit_map;
    private final Map<String, GitObject> trackedFiles = new HashMap<>();
    private String root_path;

    public Repository(String root) {
        index = new Index();
        objectStore = new ObjectStore();
        currBranch = "main";
        branch_commit_map = new HashMap<>();
        root_path = root;
        head = null;
    }

    public void add(String filePath, byte[] content) {
        index.add(filePath, new Blob(content));
    }

    public boolean commit(String message, String author) {
        if (message == null) return false;

        Map<String, GitObject> files = index.getEntries();
        if (files.isEmpty()) return false;

        // merge staged into all tracked files
        trackedFiles.putAll(files);

        // build tree from ALL tracked files
        Map<String, String> hashFileMap = new HashMap<>();
        for (Map.Entry<String, GitObject> entry : trackedFiles.entrySet()) {
            hashFileMap.put(entry.getKey(), entry.getValue().hash());
            objectStore.save(entry.getValue());
        }

        Tree tree = new Tree(hashFileMap);
        objectStore.save(tree);

        Commit commit = new Commit(message, tree.hash(), head, new Date(), author);
        objectStore.save(commit);

        head = commit.hash();
        branch_commit_map.put(currBranch, head);
        index.clear();

        return true;
    }

    public Map<String, String> revert(String commitId) {
        // validate commitId belongs to current branch
        boolean found = false;
        String hash = head;
        while (hash != null) {
            if (hash.equals(commitId)) { found = true; break; }
            Commit c = (Commit) objectStore.get(hash);
            hash = c.getParentHash();
        }
        if (!found) return new HashMap<>();

        GitObject gitObject = objectStore.get(commitId);
        if (!(gitObject instanceof Commit)) return new HashMap<>();
        Commit commit = (Commit) gitObject;

        GitObject treeObject = objectStore.get(commit.getTreeHash());
        if (!(treeObject instanceof Tree)) return new HashMap<>();
        Tree tree = (Tree) treeObject;

        Map<String, String> blobFileHashMap = tree.getBlob_file_hash_map();

        // restore files
        Map<String, String> ret = new HashMap<>();
        for (Map.Entry<String, String> entry : blobFileHashMap.entrySet()) {
            GitObject blobObject = objectStore.get(entry.getValue());
            ret.put(entry.getKey(), blobObject.serialise());
        }

        // update state
        head = commitId;
        branch_commit_map.put(currBranch, commitId);
        trackedFiles.clear();
        for (Map.Entry<String, String> entry : blobFileHashMap.entrySet())
            trackedFiles.put(entry.getKey(), objectStore.get(entry.getValue()));
        index.clear();

        return ret;
    }

    public List<Commit> log() {
        List<Commit> history = new ArrayList<>();
        String hash = head;
        while (hash != null) {
            Commit commit = (Commit) objectStore.get(hash);
            history.add(commit);
            hash = commit.getParentHash();
        }
        return history;
    }

    public void createBranch(String name) {
        branch_commit_map.put(name, head);
    }

    public void checkout(String branchName) {
        if (!branch_commit_map.containsKey(branchName))
            throw new IllegalArgumentException("Branch not found: " + branchName);
        currBranch = branchName;
        head = branch_commit_map.get(branchName);
    }
}