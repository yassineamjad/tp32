# Microservices Client et Voiture

- [247 · RestTemplate et YAML](https://mliaedu.toubkalit.com/student/courses/7/labs/247)
- [261 · WebClient et Eureka](https://mliaedu.toubkalit.com/student/courses/7/labs/261)
- [269 · Migration Eureka vers Consul](https://mliaedu.toubkalit.com/student/courses/7/labs/269)
- [254 · Déploiement Docker Compose avec Consul](https://mliaedu.toubkalit.com/student/courses/7/labs/254)
- [262 · RestTemplate, Feign et WebClient](https://mliaedu.toubkalit.com/student/courses/7/labs/262)

Compilez avec `mvn verify`. Pour le fonctionnement direct sur H2, démarrez la même application en profils `client` et `car` dans deux terminaux. Configurez `HTTP_CLIENT=resttemplate`, `CLIENT_URL=http://127.0.0.1:18021` et `CAR_URL=http://127.0.0.1:18022`.

Pour Eureka ou Consul, renseignez `FLEET_DB_PASSWORD` et `FLEET_ROOT_PASSWORD` dans l’environnement local. Lancez `DISCOVERY=eureka HTTP_CLIENT=webclient docker compose --profile eureka up -d --build` ou `DISCOVERY=consul HTTP_CLIENT=webclient docker compose --profile consul up -d --build`. Eureka est exposé sur le port 18761, Consul sur 18500 et la passerelle sur 18020.

Créez un client avec `POST /clients` et `{"nom":"Salma","age":24}`, puis une voiture avec `POST /cars` et `{"marque":"Renault","matricule":"TP-01","clientId":1}`, en remplaçant 1 par l’identifiant reçu. Vérifiez `GET /cars/{id}` et `GET /clients/{id}/cars` après l’enregistrement auprès du service de découverte.

Pour la comparaison, fixez `HTTP_CLIENT` à `resttemplate`, `feign` ou `webclient` et relancez les conteneurs client et car avec les mêmes données. Lancez `python3 compare.py --client ID` et sauvegardez le CSV pour chaque variante. Prenez un instantané `docker stats --no-stream` pendant la charge. Arrêtez uniquement le service car pour observer le mode dégradé de la route `/clients/{id}/cars`, puis relancez-le.
