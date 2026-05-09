package VersionControlSystem;

public class Blob implements GitObject{
    private final byte[] content;
    private final String hash;
    public Blob(byte[] content){
        this.content=content;
        this.hash = "blob hashed value is"+sha1(new String(content));
    }
    @Override
    public String hash() {
        return this.hash;
    }

    @Override
    public String serialise() {
        return new String(this.content);
    }
}
