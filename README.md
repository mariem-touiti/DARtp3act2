# TP3 – Activité 3-2 : Amélioration de l'application calculatrice



## Objectif

Reprendre le service de calculatrice de l'activité 2-2 (échange d'**objets**) et le transformer en **serveur multi-thread** :
- un **thread dédié** pour chaque client connecté ;
- une communication **indépendante** entre le serveur et chaque client ;
- un **compteur global** des opérations, partagé entre les threads et protégé par la **synchronisation**.

## Structure du projet

```
src
 ├── commonPackage
 │     └── Operation.java       // objet Serializable échangé
 ├── serverPackage
 │     ├── Server.java          // accepte les clients + compteur global
 │     └── ClientProcess.java   // thread dédié à un client
 └── clientPackage
       └── Client.java
```

> La classe `Operation` est dans un package commun (`commonPackage`), car le client et le serveur doivent utiliser **exactement la même classe** pour la sérialisation.

## Fonctionnement

### Classe `Operation`
Elle implémente `Serializable` et contient le premier opérande, l'opérateur et le deuxième opérande.

### Serveur (`Server.java`)
- Accepte les clients en boucle sur le port `1234`.
- Affiche le numéro d'ordre et l'adresse IP de chaque client.
- Crée un thread `ClientProcess` pour chaque client.

### Thread `ClientProcess`
- Utilise `ObjectInputStream` / `ObjectOutputStream`.
- Envoie au client son numéro d'ordre.
- Reçoit un objet `Operation`, récupère ses données, effectue le calcul et renvoie le résultat.
- Gère la division par zéro et l'opérateur invalide.
- La chaîne `"quit"` ferme la connexion de ce client.

### Client (`Client.java`)
- Lit l'opération au clavier (ex. `55 * 25`) et vérifie la syntaxe.
- Crée un objet `Operation` et l'envoie avec `writeObject()`.
- Lit le résultat avec `readObject()` et l'affiche.

## Gestion de l'accès concurrent

Le **compteur global** du nombre total d'opérations est une **ressource critique** : plusieurs threads `ClientProcess` peuvent le modifier en même temps.
Sans protection, deux threads pourraient lire la même valeur et l'incrémenter en même temps : une opération serait alors perdue.

On utilise donc une méthode **`synchronized`** : un seul thread à la fois peut modifier le compteur.

```java
private static int compteurOperations = 0;

public static synchronized int incrementerCompteur() {
    compteurOperations++;
    return compteurOperations;
}
```

À chaque opération calculée, le compteur est incrémenté et sa nouvelle valeur est affichée dans la console du serveur :

```
Client n°2 : 6.0 - 8.0 = -2.0  |  Total des operations traitees : 3
```

## Tests

### 1. Plusieurs clients en local

1. Lancer `Server`.
2. Lancer `Client` plusieurs fois.

> Dans IntelliJ : `Run` → `Edit Configurations…` → `Client` → `Modify options` → cocher **Allow multiple instances**.

**Console du serveur** (clients, opérations et compteur global) :



### 2. Réseau local

1. Lancer `Server` sur une machine et noter son adresse IP (`ipconfig`).
2. Dans `Client.java`, remplacer `"localhost"` par cette adresse IP :

```java
InetAddress ipServeur = InetAddress.getByName("10.175.127.246");
```

3. Lancer `Client` sur les autres machines du même réseau.

## Synthèse

Le service de calculatrice fonctionne maintenant avec **plusieurs clients en parallèle**. Chaque client a son propre thread `ClientProcess` et échange des **objets `Operation`** avec le serveur, indépendamment des autres clients.
Le compteur global est partagé entre tous les threads. Grâce à la méthode `synchronized`, il s'incrémente correctement et reste **cohérent**, même quand plusieurs clients envoient des opérations en même temps.
