# TP 32 : Mise en place d’un pipeline CI/CD microservices avec Jenkins, GitHub, SonarQube, Docker Compose et Ngrok

- Build, Docker et webhook GitHub — `jenkins/TP30.Jenkinsfile` construit l’API étudiants et déploie sa version sur un port local.
- Pipeline microservices — `jenkins/TP32.Jenkinsfile` lance Maven, contrôle la qualité avec SonarQube et déploie la flotte en mode Eureka.

Créez un Pipeline **from SCM** pour chaque fichier. Sélectionnez une branche publiée et configurez les identifiants Jenkins pour lire le dépôt privé. Utilisez un agent Linux avec Java 21, Maven, Docker Compose et curl. Les commandes HTTP locales et Docker supposent que l’agent voit les ports de l’hôte qui exécute Docker.

Pour le TP 32, définissez `SONAR_HOST_URL` dans l’environnement Jenkins et créez les trois identifiants de type Secret text référencés dans le pipeline. Lancez le job manuellement une fois et vérifiez Maven, l’analyse et les endpoints de la passerelle.

Pour le déclenchement depuis GitHub, utilisez la configuration ngrok prévue par votre environnement, configurez le webhook `/github-webhook/` et limitez-le à l’événement push. Vérifiez que le webhook reçoit le push et que Jenkins l’associe au job attendu. Le dépôt ne contient ni jeton GitHub, ni identifiant SonarQube, ni URL de tunnel.
