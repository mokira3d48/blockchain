import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import utils.StringUtil;
import models.*;


public class App {

    public static int level = 4;
    public static ArrayList<Bloc> blockchain = new ArrayList<>();
    public static Map<String, TransactionOutput> utxos = new HashMap<>();

    public static void addBloc(Bloc bloc) {
        bloc.mining(level);
        blockchain.add(bloc);
    }

    public static boolean verifyBlockchain(ArrayList<Bloc> blockchain) {
        if (blockchain.size() == 1)
            return true;

        for (int i = 1; i < blockchain.size(); i++) {
            Bloc prevBlock = blockchain.get(i - 1);
            Bloc currentBlock = blockchain.get(i);

            if (!currentBlock.hash_bloc_prec.equals(prevBlock.hash_bloc)) {
                return false;
            }
        }
        return true;
    }

    public static void simulateMining() {
        addBloc(new Bloc("0", "Une donnée"));
        addBloc(new Bloc(blockchain.get(blockchain.size() -1).hash_bloc, "nouvelle donnée"));
        addBloc(new  Bloc(blockchain.get(blockchain.size() -1).hash_bloc, "Nouvelle donnée 3"));

        String blockchainJson = StringUtil.getJson(blockchain);
        System.out.print(blockchainJson);

        System.out.println("Blockchain verifying...\n" + verifyBlockchain(blockchain));
    }

    /**
     * This function that enables to get the balance from an instance of Wallet.
     *  
     * @param wallet
     * @return
     */
    public static float getBalance(Wallet wallet) {
        float total = 0;
        for (TransactionOutput utxo : utxos.values()) {
            if (utxo.isMine(wallet.getPublicKey())) {
                total += utxo.amount;
            }
        }
        return total;
    }

    /**
     * This function enables to create an new transaction between two instances
     * of different wallets.
     * 
     * @param sender The wallet of the sender.
     * @param receiver The wallet of the receiver.
     * @param amount The amount that the sender want to send the the receiver.
     * @return The instance the transaction created.
     */
    public static Transaction createTransaction(Wallet sender, Wallet receiver, float amount) {
        ArrayList<TransactionInput> entrees = new ArrayList<>();
        for (TransactionOutput utxo : utxos.values()) {
            if (utxo.isMine(sender.getPublicKey())) {
                entrees.add(new TransactionInput(utxo.id));
            }
        }
        Transaction tx = new Transaction(
            sender.getPublicKey(),
            receiver.getPublicKey(),
            amount, entrees
        );
        tx.createSignature(sender.getPrivateKey());
        return tx;
    }

    public static void printBalances(String title, Wallet alice, Wallet bob) {
        System.out.println(
            title
            + " -> Alice : "
            + Float.toString(getBalance(alice))
            + " | Bob : "
            + Float.toString(getBalance(bob))
        );
    }

    public static void simulateTransaction() {
        // 1. Les portefeuilles
        Wallet alice = new Wallet();
        Wallet bob = new Wallet();

        // 2. Genesis : Alice reçoit ses 100 premières pièces
        TransactionOutput genesis = new TransactionOutput(
            alice.publicKey, 100f, "genesis", 0
        );
        utxos.put(genesis.id, genesis);
        addBloc(new Bloc("0", "genesis " + genesis.id));
        printBalances("Départ", alice, bob);

        // 3. Alice envoie 40 à Bob
        Transaction tx = createTransaction(alice, bob, 40f);
        if (!tx.processTransaction(utxos)) {
            System.out.println("Transaction refusée.");
            return;
        }

        // 4. La transaction est inscrite dans un bloc
        String hashPrecedent = blockchain.get(blockchain.size() - 1).hash_bloc;
        addBloc(new Bloc(hashPrecedent, tx.id));
        printBalances("Après la transaction", alice, bob);

        // 5. Vérifications
        System.out.println("Rejeu accepté ? " + tx.processTransaction(utxos));
        System.out.println("500 accepté ? "
            + createTransaction(alice, bob, 500f).processTransaction(utxos));
        System.out.println("Chaîne valide ? " + verifyBlockchain(blockchain));
    }

    public static void main(String[] args) throws Exception {
        System.out.println();
        simulateTransaction();
    }
}
