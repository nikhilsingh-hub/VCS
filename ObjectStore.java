package VersionControlSystem;

import java.util.HashMap;
import java.util.Map;

public class ObjectStore {
    private Map<String, GitObject> hash_content_map = new HashMap<>();

    public void save(GitObject gitObject){
        hash_content_map.put(gitObject.hash(), gitObject);
    }

    public GitObject get(String hash) {
        return hash_content_map.getOrDefault(hash, null);
    }

    public boolean exists(String hash) {
        return hash_content_map.containsKey(hash);
    }
}
