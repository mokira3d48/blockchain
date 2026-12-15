package models;

import java.security.PublicKey;
import utils.StringUtil;

/* Implementation of TransactionOutput  
   An instance of this class represent a note what we create.

   * `id`: the unique ID of the note.
   * `reciepient`: The owner of this note.
   * `amount`: How much is it worth?
   * `parentTransactionId`: What transaction's ID created it?
 */
public class TransactionOutput {
    public String id;
    public PublicKey reciepient;
    public float amount;
    public String parentTransactionId;

    public TransactionOutput(PublicKey reciepient, float amount,
                             String parentTransactionId, int index) {
        this.reciepient = reciepient;
        this.amount = amount;
        this.parentTransactionId = parentTransactionId;
        this.id = StringUtil.applySha256(
            StringUtil.getStringFromKey(reciepient)
            + "\n" + this.amount
            + "\n" + this.parentTransactionId
            + "\n" + Integer.toString(index)
        );
    }

    public float getAmount() { return this.amount; }

    /**
     * This function enables to check whether this output is mine.
     * 
     * @param key The public key of the wallet that we want to use to compare. 
     * @return Whether the both public keys are equals. In this case,
     *         this transaction output (note) belongs to the wallet whose
     *         the public key is passed as argument.
     */
    public boolean isMine(PublicKey key) {
        return reciepient.equals(key);
    }
}
