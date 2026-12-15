package models;

import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

// import models.TransactionInput;
// import models.TransactionOutput;
// import models.Transaction;

public class Wallet {
    private PrivateKey privateKey;
	private PublicKey publicKey;
	private Map<String, TransactionOutput> UTXOs = new HashMap<>();

    public void generateKeyPair() {
		try {
            java.security.Security.addProvider(
                new org.bouncycastle.jce.provider.BouncyCastleProvider()
            );
			KeyPairGenerator keyGen = KeyPairGenerator.getInstance("ECDSA","BC");
			SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
			ECGenParameterSpec ecSpec = new ECGenParameterSpec("prime192v1");
			// Initialize the key generator and generate a KeyPair
			keyGen.initialize(ecSpec, random); //256 
	        KeyPair keyPair = keyGen.generateKeyPair();
	        // Set the public and private keys from the keyPair
	        this.privateKey = keyPair.getPrivate();
	        this.publicKey = keyPair.getPublic();
		} catch(Exception e) {
			throw new RuntimeException(e);
		}
	}

    public Wallet() {
        generateKeyPair();
    }

    public PrivateKey getPrivateKey() { return this.privateKey; }
    public PublicKey getPublicKey() { return this.publicKey; }

	private int updateUTXO() {
		int num_update = 0;
		for (Map.Entry<String, TransactionOutput> item: Transaction.UTXOs.entrySet()) {
			String transactionId = item.getKey();
			TransactionOutput transactionOutput = item.getValue();
			if (!this.UTXOs.containsKey(item.getKey())) {
				if (transactionOutput.isMine(this.publicKey)) {
					this.UTXOs.put(transactionId, transactionOutput);
					num_update ++;
				}
			}
		}
		return num_update;
	}

	public float getBalance() {
		float balance = 0.0f;
		this.updateUTXO();
		for (Map.Entry<String, TransactionOutput> item: this.UTXOs.entrySet()) {
			TransactionOutput transactionOutput = item.getValue();
			balance += transactionOutput.getAmount();
		}
		return balance;
	}

	public Transaction sendMoney(float amount, PublicKey receiver) {
		if (this.getBalance() < amount) {
			System.err.println("Insufficent fund!");
			return null;
		}
		/* Retrieval of all of notes necessary to spent to initialize
		   a new transaction according the amount. */
		List<TransactionInput> inputs = new ArrayList<>();
		float total = 0.0f;
		for (Map.Entry<String, TransactionOutput> item: this.UTXOs.entrySet()) {
			TransactionOutput transactionOutput = item.getValue();
			total += transactionOutput.getAmount();
			inputs.add(new TransactionInput(transactionOutput.id));
			if (total >= amount) {
				break;
			}
			
		}
		/** We create the instance of the transaction and sign it. */
		Transaction tr = new Transaction(this.publicKey, receiver, amount, inputs);
		tr.createSignature(this.privateKey);
		/** Remove all notes from the utxo according the transaction inputs
		 *  selected. */
		for (TransactionInput input : inputs) {
            this.UTXOs.remove(input.transactionOutputId);
        }
		return tr;
	}
}
