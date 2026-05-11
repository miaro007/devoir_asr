/*
 * TP1 – Émetteur Multicast (C++)
 * Traduction du MulticastSender.java (exo1.pdf)
 *
 * Compilation : g++ -o MulticastSender MulticastSender.cpp
 * Utilisation : ./MulticastSender <adresse_multicast> <port>
 *               Exemple : ./MulticastSender 239.0.0.1 5000
 */

#include <iostream>
#include <string>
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

    // ---- TTL multicast = 1 (LAN seulement, défaut Java) ----
    unsigned char ttl = 1;
    if (setsockopt(sock, IPPROTO_IP, IP_MULTICAST_TTL, &ttl, sizeof(ttl)) < 0) {
        perror("setsockopt IP_MULTICAST_TTL");
        close(sock);
        return 1;
    }

    // ---- Adresse de destination (groupe multicast + port) ----
    struct sockaddr_in dest;
    std::memset(&dest, 0, sizeof(dest));
    dest.sin_family      = AF_INET;
    dest.sin_addr.s_addr = inet_addr(multicast_addr);
    dest.sin_port        = htons(port);

    // ---- Rejoindre le groupe en tant qu'émetteur (ms.joinGroup(ia)) ----
    struct ip_mreq mreq;
    mreq.imr_multiaddr.s_addr = inet_addr(multicast_addr);
    mreq.imr_interface.s_addr = htonl(INADDR_ANY);
    setsockopt(sock, IPPROTO_IP, IP_ADD_MEMBERSHIP, &mreq, sizeof(mreq));

    std::cout << "Begin typing (return to send, ctrl-C to quit):" << std::endl;

    // ---- Lecture clavier et envoi (équivalent stdin.readLine()) ----
    std::string line;
    while (std::getline(std::cin, line)) {
        if (sendto(sock, line.c_str(), line.size(), 0,
                   (struct sockaddr*)&dest, sizeof(dest)) < 0) {
            perror("sendto");
            break;
        }
    }

    setsockopt(sock, IPPROTO_IP, IP_DROP_MEMBERSHIP, &mreq, sizeof(mreq));
    close(sock);
    return 0;
}
