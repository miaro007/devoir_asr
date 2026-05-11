/*
 * TP1 – Récepteur Multicast (C++)
 * Traduction du MulticastReceiver.java (exo1.pdf)
 *
 * Compilation : g++ -o MulticastReceiver MulticastReceiver.cpp
 * Utilisation : ./MulticastReceiver <adresse_multicast> <port>
 *               Exemple : ./MulticastReceiver 239.0.0.1 5000
 */

#include <iostream>
#include <cstring>
#include <cstdlib>
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>
#include <unistd.h>

int main(int argc, char* argv[]) {
    if (argc < 3) {
        std::cerr << "Usage: " << argv[0]
                  << " <adresse_multicast_classe_D> <port>" << std::endl;
        return 1;
    }

    const char* multicast_addr = argv[1];
    int port = std::atoi(argv[2]);

    // ---- Création de la socket UDP ----
    int sock = socket(AF_INET, SOCK_DGRAM, 0);
    if (sock < 0) {
        perror("socket");
        return 1;
    }

    // ---- Option SO_REUSEADDR (équivalent ms.setReuseAddress(true)) ----
    int reuse = 1;
    if (setsockopt(sock, SOL_SOCKET, SO_REUSEADDR, &reuse, sizeof(reuse)) < 0) {
        perror("setsockopt SO_REUSEADDR");
        close(sock);
        return 1;
    }

    // ---- Liaison au port d'écoute ----
    struct sockaddr_in addr;
    std::memset(&addr, 0, sizeof(addr));
    addr.sin_family      = AF_INET;
    addr.sin_addr.s_addr = htonl(INADDR_ANY);
    addr.sin_port        = htons(port);

    if (bind(sock, (struct sockaddr*)&addr, sizeof(addr)) < 0) {
        perror("bind");
        close(sock);
        return 1;
    }

    // ---- Rejoindre le groupe multicast (ms.joinGroup(ia)) ----
    struct ip_mreq mreq;
    mreq.imr_multiaddr.s_addr = inet_addr(multicast_addr);
    mreq.imr_interface.s_addr = htonl(INADDR_ANY);

    if (setsockopt(sock, IPPROTO_IP, IP_ADD_MEMBERSHIP, &mreq, sizeof(mreq)) < 0) {
        perror("setsockopt IP_ADD_MEMBERSHIP");
        close(sock);
        return 1;
    }

    std::cout << "Joined multicast group " << multicast_addr << std::endl;

    // ---- Boucle de réception ----
    char buffer[1024];
    struct sockaddr_in sender;
    socklen_t sender_len = sizeof(sender);

    while (true) {
        std::memset(buffer, 0, sizeof(buffer));
        int nbytes = recvfrom(sock, buffer, sizeof(buffer) - 1, 0,
                              (struct sockaddr*)&sender, &sender_len);
        if (nbytes < 0) {
            perror("recvfrom");
            break;
        }
        buffer[nbytes] = '\0';
        std::cout << "Received " << nbytes << " bytes from "
                  << inet_ntoa(sender.sin_addr) << ": " << buffer << std::endl;
    }

    // ---- Quitter le groupe (ms.leaveGroup(ia)) ----
    setsockopt(sock, IPPROTO_IP, IP_DROP_MEMBERSHIP, &mreq, sizeof(mreq));
    close(sock);
    return 0;
}
