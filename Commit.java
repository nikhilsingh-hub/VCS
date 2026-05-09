package VersionControlSystem;

import java.util.Collections;
import java.util.Date;

public class Commit implements GitObject{
    private final String message;
    private final String hash;
    private final String treeHash;
    private final String parentCommitHash;
    private final Date date;
    private final String author;

    public Commit(String message, String treeHash, String parentCommitHash, Date date, String author){

        this.message = message;
        this.hash = sha1(this.serialise());
        this.treeHash = treeHash;
        this.parentCommitHash = parentCommitHash;
        this.date = date;
        this.author = author;
    }

    public String getTreeHash(){
        return this.treeHash;
    }

    public String getParentHash(){
        return this.parentCommitHash;
    }

    public String getMessage(){
        return this.message;
    }

    public String getAuthor(){
        return this.author;
    }


    @Override
    public String hash() {
        return this.hash;
    }

    @Override
    public String serialise() {
        return "CommitHash: "+hash+" ; TreeHash: "+treeHash+" ; ParentCommitHash: "+parentCommitHash+" ; message: "+message+" ; Date: "+date+" ; Author: "+author;
    }
}
