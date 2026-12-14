package models;

import utils.StringUtil;

// import java.util.Date;

public class Bloc {
    public String hash_bloc_prec;
    public String hash_bloc;
    private String payload;
    private long timestamp;
    private int nonce;

    public Bloc(String hash_bloc_prec, String payload) {
        this.hash_bloc_prec = hash_bloc_prec;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis() / 1000;
        this.hash_bloc = calculateHash();
    }

    public String calculateHash() {
        String data = hash_bloc_prec + 
            payload + 
            Long.toString(timestamp) + 
            Integer.toString(nonce);

        String sha = StringUtil.applySha256(data);
        
        return sha;
    }

    public void mining(int level) {
        String difficulty = StringUtil.getDificultyString(level);

        while(!hash_bloc.substring(0, level).equals(difficulty)) {
            this.nonce++;
            hash_bloc = calculateHash();
        }

        System.out.println("Minage réussi ! \n" + hash_bloc);
    }
}