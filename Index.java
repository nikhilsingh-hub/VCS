package VersionControlSystem;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Index{
    private Map<String, GitObject> staged; // path->blob storage

    public Index(){
        this.staged=new HashMap<>();
    }
    public void add(String path, GitObject file){
        staged.put(path, file);
    }
    public boolean remove(String path){
        if(staged.containsKey(path)) {
            staged.remove(path);
            return true;
        }
        return false;
    }

    public Map<String, GitObject> getEntries() { return Collections.unmodifiableMap(staged); }

    public void clear() { staged.clear(); }

}
