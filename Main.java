package VersionControlSystem;

public class Main {
    public static void main(String[] args) {

        Repository repo = new Repository("/project");

        // ── Initial commit ────────────────────────────────────────────
        repo.add("main.java",  "public class Main {}".getBytes());
        repo.add("utils.java", "public class Utils {}".getBytes());
        repo.commit("initial commit", "nikhil");

        System.out.println("=== After initial commit ===");
        printLog(repo);

        // ── Second commit ─────────────────────────────────────────────
        repo.add("main.java", "public class Main { void run() {} }".getBytes());
        repo.commit("add run method", "nikhil");

        System.out.println("\n=== After second commit ===");
        printLog(repo);

        // ── Branch ────────────────────────────────────────────────────
        repo.createBranch("feature");
        repo.checkout("feature");

        repo.add("feature.java", "public class Feature {}".getBytes());
        repo.commit("add feature", "nikhil");

        System.out.println("\n=== Feature branch log ===");
        printLog(repo);

        // ── Revert ────────────────────────────────────────────────────
        String firstCommitId = repo.log().get(repo.log().size() - 1).hash();
        // get oldest commit (initial) and revert to it
        // Note: revert on feature branch only has 1 commit, so revert main instead

        repo.checkout("main");
        String initialCommitId = repo.log().get(repo.log().size() - 1).hash();

        System.out.println("\n=== Reverting main to initial commit ===");
        var files = repo.revert(initialCommitId);
        files.forEach((path, content) ->
                System.out.println("  " + path + " → " + content));

        System.out.println("\n=== Main log after revert ===");
        printLog(repo);
    }

    static void printLog(Repository repo) {
        for (Commit c : repo.log())
            System.out.println("  [" + c.hash().substring(0, 7) + "] "
                    + c.getMessage() + " — " + c.getAuthor());
    }
}