package src.main.java.com.rhomdev.api;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.Scanner;

public class test {

    public static void main(String[] args) {
        int port = 5000;       // Port à saisir dans l'appli Android
        long delayMs = 2000;   // 2 secondes entre chaque requête auto

        System.out.println("=== TEST SERVEUR API_COM ===");
        afficherIPLocale();
        System.out.println("Port d'écoute : " + port);
        System.out.println("En attente de connexion du téléphone...\n");

        API_COM.Serveur serveur = new API_COM.Serveur(port, delayMs);
        serveur.start();

        // Boucle console pour contrôler et inspecter pendant le test
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Commandes console : [s] statut des données | [d <ms>] changer le délai | [q] quitter");

            while (serveur.isAlive()) {
                if (!scanner.hasNextLine()) break;
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("q")) {
                    System.out.println("Arrêt du serveur...");
                    serveur.stopServer();
                    break;
                } else if (input.equalsIgnoreCase("s")) {
                    System.out.println("--- État des listes reçues ---");
                    System.out.println("TaskLoad   : " + serveur.getData_TaskLoad().size());
                    System.out.println("TaskFinish : " + serveur.getData_TaskFinish().size());
                    System.out.println("Worker     : " + serveur.getData_Worker().size());
                    System.out.println("ConsuProd  : " + serveur.getData_Consu_Prod().size());
                } else if (input.startsWith("d ")) {
                    try {
                        long newDelay = Long.parseLong(input.substring(2).trim());
                        serveur.setDelayMs(newDelay);
                        System.out.println("Nouveau délai appliqué : " + newDelay + " ms");
                    } catch (NumberFormatException e) {
                        System.out.println("Format invalide. Exemple : d 1000");
                    }
                }
            }
        }

        try {
            serveur.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Serveur arrêté.");
    }

    private static void afficherIPLocale() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) continue;
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (!addr.isLoopbackAddress() && addr.getHostAddress().indexOf(':') == -1) {
                        System.out.println("IP locale (" + ni.getDisplayName() + ") : " + addr.getHostAddress());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Impossible de récupérer l'IP locale : " + e.getMessage());
        }
    }
}
