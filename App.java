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

            if (!currentBlock.getPreviousHash().equals(prevBlock.getHash())) {
                return false;
            }
        }
        return true;
    }

    public static void simulateMining() {
        addBloc(new Bloc("0"));
        addBloc(new Bloc(blockchain.get(blockchain.size() -1).getHash()));
        addBloc(new Bloc(blockchain.get(blockchain.size() -1).getHash()));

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
        // 1. Les portefeuilles, et la carte des UTXO que les transactions partagent
        Wallet coinbase = new Wallet();
        Wallet alice = new Wallet();
        Wallet bob = new Wallet();
        Transaction.UTXOs = utxos;

        // 2. Genesis : une transaction de la coinbase donne 100 pièces à Alice
        Transaction genesisTx = new Transaction(
            coinbase.getPublicKey(), alice.getPublicKey(), 100f, new ArrayList<>()
        );
        genesisTx.createSignature(coinbase.getPrivateKey());
        genesisTx.id = "genesis";
        TransactionOutput genesisOutput = new TransactionOutput(
            alice.getPublicKey(), 100f, genesisTx.id, 0
        );
        genesisTx.outputs.add(genesisOutput);
        utxos.put(genesisOutput.id, genesisOutput);

        Bloc genesisBloc = new Bloc("0");
        genesisBloc.addTransaction(genesisTx);
        addBloc(genesisBloc);
        printBalances("Départ", alice, bob);

        // 3. Alice envoie 40 à Bob : le portefeuille choisit les entrées et signe
        Transaction tx = alice.sendMoney(40f, bob.getPublicKey());

        // 4. Le bloc traite la transaction, puis il est miné et ajouté à la chaîne
        Bloc bloc = new Bloc(blockchain.get(blockchain.size() - 1).getHash());
        if (!bloc.addTransaction(tx)) {
            System.out.println("Transaction refusée.");
            return;
        }
        addBloc(bloc);
        printBalances("Après la transaction", alice, bob);

        // 5. Vérifications
        System.out.println("Rejeu accepté ? " + tx.processTransaction());
        Transaction tropGrosse = alice.sendMoney(500f, bob.getPublicKey());
        System.out.println("500 accepté ? "
            + (tropGrosse != null && tropGrosse.processTransaction()));
        System.out.println("Chaîne valide ? " + verifyBlockchain(blockchain));
    }

    public static void main(String[] args) throws Exception {
        System.out.println();
        simulateTransaction();
    }
}
