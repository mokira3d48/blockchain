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

    public boolean isMine(PublicKey key) {
        return reciepient.equals(key);
    }
}
