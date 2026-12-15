package models;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

import utils.StringUtil;

public class Transaction {
    public String id;
    public PublicKey sender;
    public PublicKey receiver;
    public float amount;
    public long timestamp;
    public byte[] signature;
    public List<TransactionOutput> outputs;
    public List<TransactionInput> inputs;
    public static Map<String, TransactionOutput> UTXOs = null;

    {
        inputs = new ArrayList<>();
        outputs = new ArrayList<>();
    }

    public Transaction(PublicKey sender, PublicKey receiver, float amount,
                       List<TransactionInput> inputs) {
        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
        this.inputs = inputs;
        this.timestamp = System.currentTimeMillis() / 1000;
    }

    public void createSignature(PrivateKey privateKey) {
        this.signature = StringUtil.applyECDSASig(privateKey, this.getRawData()); 
    }

    public boolean verifySignature() {
        return StringUtil.verifyECDSASig(this.sender, this.getRawData(), this.signature);
    }

    private String getRawData() {
        StringBuilder data = new StringBuilder()
            .append(StringUtil.getStringFromKey(sender)).append('\n')
            .append(StringUtil.getStringFromKey(receiver)).append('\n')
            .append(amount).append('\n')
            .append(timestamp);
        
        for (TransactionInput input : inputs) {
            data.append('\n').append(input.transactionOutputId);   // les entrées sont signées aussi
        }
        return data.toString();
    }

    public boolean processTransaction() {
        if (!this.verifySignature()) {
            System.err.println("Sender not valid.");
            return false;
        }
        if (!(this.amount > 0)) {
            /* For example, sending -5 to receiver allows sender to earn 5. */
            System.err.println("Invalid amount!");
            return false;
        }

        Set<String> spent = new HashSet<>();
        float total = 0;
        for (TransactionInput input : inputs) {
            TransactionOutput utxo = UTXOs.get(input.transactionOutputId);
            if (utxo == null) {
                System.err.println("Input unknown or already spent.");

                return false;
            }
            if (!spent.add(input.transactionOutputId)) {
                System.err.println("Duplicated entry.");
                return false;
            }
            if (!utxo.isMine(sender)) {
                System.err.println("This output doesn't belong to the sender.");
                return false;
            }
            input.utxo = utxo;
            total += utxo.amount;
        }

        if (total < this.amount) {
            System.err.println("Solde insuffisant.");
            return false;
        }

        id = StringUtil.applySha256(this.getRawData());
        this.outputs.add(new TransactionOutput(receiver, amount, id, 0));
        float change = total - this.amount;
        if (change > 0) {
            this.outputs.add(new TransactionOutput(sender, change, id, 1));
        }

        for (String spentId : spent) {
            UTXOs.remove(spentId);
        }
        for (TransactionOutput output : outputs) {
            UTXOs.put(output.id, output);
        }
        return true;
    }
}
