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
       System.out.println("\n========== SIMULATION DE TRANSACTIONS ==========");

        // 1. Les portefeuilles, et la carte des UTXO que les transactions partagent
        Wallet coinbase = new Wallet();
        Wallet alice = new Wallet();
        Wallet bob = new Wallet();
        Transaction.UTXOs = utxos;
        System.out.println("Trois portefeuilles sont créés : la coinbase, Alice et Bob.");
        System.out.println("La coinbase sert uniquement à offrir les toutes premières pièces.");
        System.out.println("Miner un bloc, c'est trouver un hash qui commence par "
            + level + " zéros.");

        // 2. Bloc 0 (genesis) : la coinbase donne 100 pièces à Alice
        System.out.println("\n--- Bloc 0 (genesis) : la coinbase offre 100 pièces à Alice ---");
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

        Bloc bloc0 = new Bloc("0");
        bloc0.addTransaction(genesisTx);
        System.out.println("Minage du bloc 0 en cours...");
        addBloc(bloc0);
        System.out.println("Le bloc 0 est ajouté à la chaîne.");
        printBalances("Soldes après le bloc 0", alice, bob);

        // 3. Bloc 1 : un paiement simple, avec de la monnaie rendue
        System.out.println("\n--- Bloc 1 : un paiement simple avec de la monnaie rendue ---");
        Bloc bloc1 = new Bloc(blockchain.get(blockchain.size() - 1).getHash());
        System.out.println("Alice envoie 40 pièces à Bob.");
        System.out.println("Elle n'a qu'un billet de 100 : elle le dépense en entier, "
            + "puis elle reçoit 60 pièces de monnaie rendue.");
        Transaction tx1 = alice.sendMoney(40f, bob.getPublicKey());
        System.out.println(
            bloc1.addTransaction(tx1)
            ? "-> La transaction est acceptée."
            : "-> La transaction est refusée."
        );
        System.out.println("Minage du bloc 1 en cours...");
        addBloc(bloc1);
        System.out.println("Le bloc 1 est ajouté à la chaîne.");
        printBalances("Soldes après le bloc 1", alice, bob);

        // 4. Bloc 2 : deux transactions dans le même bloc
        System.out.println("\n--- Bloc 2 : deux transactions dans le même bloc ---");
        Bloc bloc2 = new Bloc(blockchain.get(blockchain.size() - 1).getHash());
        System.out.println("Première transaction : Bob envoie 10 pièces à Alice.");
        Transaction tx2 = bob.sendMoney(10f, alice.getPublicKey());
        System.out.println(bloc2.addTransaction(tx2)
            ? "-> La transaction est acceptée."
            : "-> La transaction est refusée.");
        System.out.println("Seconde transaction : Alice envoie 5 pièces à Bob.");
        Transaction tx3 = alice.sendMoney(5f, bob.getPublicKey());
        System.out.println(bloc2.addTransaction(tx3)
            ? "-> La transaction est acceptée."
            : "-> La transaction est refusée.");
        System.out.println("Minage du bloc 2 en cours...");
        addBloc(bloc2);
        System.out.println("Le bloc 2 est ajouté à la chaîne.");
        printBalances("Soldes après le bloc 2", alice, bob);

        // 5. Bloc 3 : un paiement qui regroupe plusieurs billets
        System.out.println("\n--- Bloc 3 : un paiement qui regroupe plusieurs billets ---");
        Bloc bloc3 = new Bloc(blockchain.get(blockchain.size() - 1).getHash());
        System.out.println("Alice envoie 62 pièces à Bob.");
        Transaction tx4 = alice.sendMoney(62f, bob.getPublicKey());
        System.out.println("Aucun de ses billets ne suffit seul : elle en regroupe "
            + tx4.inputs.size() + ".");
        System.out.println(bloc3.addTransaction(tx4)
            ? "-> La transaction est acceptée."
            : "-> La transaction est refusée.");
        System.out.println("Bob envoie 20 pièces à Alice.");
        Transaction tx5 = bob.sendMoney(20f, alice.getPublicKey());
        System.out.println(bloc3.addTransaction(tx5)
            ? "-> La transaction est acceptée."
            : "-> La transaction est refusée.");
        System.out.println("Minage du bloc 3 en cours...");
        addBloc(bloc3);
        System.out.println("Le bloc 3 est ajouté à la chaîne.");
        printBalances("Soldes après le bloc 3", alice, bob);

        // 6. Trois transactions qui doivent être refusées (le bloc d'essai n'est pas miné)
        System.out.println("\n--- Trois essais de transactions invalides ---");
        Bloc essai = new Bloc(blockchain.get(blockchain.size() - 1).getHash());

        System.out.println("Essai 1 : Bob veut envoyer 500 pièces, mais il n'en a que "
            + bob.getBalance() + ".");
        Transaction tropGrosse = bob.sendMoney(500f, alice.getPublicKey());
        System.out.println(essai.addTransaction(tropGrosse)
            ? "-> Anomalie : la transaction a été acceptée !"
            : "-> Refusée : Bob n'a pas assez de pièces.");

        System.out.println("Essai 2 : un tricheur rejoue le premier paiement (Alice vers Bob, 40 pièces).");
        System.out.println(essai.addTransaction(tx1)
            ? "-> Anomalie : la transaction a été acceptée !"
            : "-> Refusée : les billets qu'elle dépense ont déjà été dépensés.");

        System.out.println("Essai 3 : Bob signe un paiement de 10 pièces, "
            + "puis un tricheur change le montant en 70 pièces.");
        Transaction falsifiee = bob.sendMoney(10f, alice.getPublicKey());
        falsifiee.amount = 70f;
        System.out.println(essai.addTransaction(falsifiee)
            ? "-> Anomalie : la transaction a été acceptée !"
            : "-> Refusée : la signature ne correspond plus au montant.");
        printBalances("Soldes après les essais (ils n'ont pas changé)", alice, bob);

        // 7. Bilan
        System.out.println("\n--- Bilan ---");
        float total = alice.getBalance() + bob.getBalance();
        System.out.println("Total des pièces : " + total
            + " (la coinbase en avait offert 100 : aucune pièce n'a été perdue).");
        System.out.println("La chaîne contient " + blockchain.size() + " blocs :");
        for (int i = 0; i < blockchain.size(); i++) {
            Bloc bloc = blockchain.get(i);
            String precedent = bloc.getPreviousHash().equals("0")
                ? "0"
                : bloc.getPreviousHash().substring(0, 10) + "...";
            System.out.println("Bloc " + i + " : " + bloc.transactions.size()
                + " transaction(s), hash " + bloc.getHash().substring(0, 10)
                + "..., hash précédent " + precedent);
        }
        System.out.println(verifyBlockchain(blockchain)
            ? "Les blocs sont bien chaînés : la chaîne est valide."
            : "Les blocs ne sont pas bien chaînés : la chaîne est invalide.");
    }

    public static void main(String[] args) throws Exception {
        System.out.println();
        simulateTransaction();
    }
}
