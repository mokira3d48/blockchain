package models;

import java.util.List;
import java.util.ArrayList;

import utils.StringUtil;

// import java.util.Date;

public class Bloc {
    private String previousHash;
    private String hash;
    public String merkleRoot;
    public List<Transaction> transactions;
    private long timestamp;
    private int nonce;

    {
        this.transactions = new ArrayList<>();
    }

    public Bloc(String previousHash) {
        this.previousHash = previousHash;
        this.timestamp = System.currentTimeMillis() / 1000;
        // this.hash = calculateHash();
    }

    public String getHash() { return this.hash; }
    public String getPreviousHash() { return this.previousHash; }

    public String calculateHash() {
        String data = this.previousHash + "\n" 
            + this.merkleRoot + "\n"
            + Long.toString(timestamp) + "\n"
            + Integer.toString(nonce);
        String sha = StringUtil.applySha256(data);
        return sha;
    }

    public boolean addTransaction(Transaction transaction) {
        if (transaction == null) {
            return false;
        }
        if (!"0".equals(this.previousHash)) {
            if (!transaction.processTransaction()) {
                System.err.println("The transaction not processed.");
                return false;
            }
        }
        this.transactions.add(transaction);
        System.out.println("Transaction processed successfully.");
        return true;
    }

    public void mining(int level) {
        String difficulty = StringUtil.getDificultyString(level);
        merkleRoot = StringUtil.getMerkleRoot(this.transactions);
        this.hash = calculateHash();
        while(!this.hash.substring(0, level).equals(difficulty)) {
            this.nonce++;
            this.hash = calculateHash();
        }

        System.out.println("Minage réussi ! \n" + this.hash);
    }
}