package models;

public class TransactionInput {
    public String transactionOutputId;
    public TransactionOutput utxo;

    public TransactionInput(String transactionOuputId) {
        this.transactionOutputId = transactionOuputId;
    }
    
}
