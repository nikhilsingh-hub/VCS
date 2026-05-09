package VersionControlSystem;

import java.util.LinkedHashMap;
import java.util.Map;

public class Tree implements GitObject{
    private final Map<String, String> blob_file_hash_map; // hash-fileBlob map
    private final String hash;

    public Tree(Map<String, String> blobFileHashMap) {
        blob_file_hash_map = new LinkedHashMap<>(blobFileHashMap);
        this.hash = sha1(serialise());
    }

    public Map<String, String> getBlob_file_hash_map(){
        return this.blob_file_hash_map;
    }

    @Override
    public String hash() {
        return this.hash;
    }

    @Override
    public String serialise() {
        StringBuilder sb = new StringBuilder();
        for(Map.Entry<String, String> entry: blob_file_hash_map.entrySet()){
            sb.append("FilePath: "+entry.getKey()+" , Blob Hash: "+entry.getValue());
        }
        return sb.toString();
    }
}
