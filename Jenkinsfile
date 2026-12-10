pipeline {
    agent any
    stages {
        stage('Build & Test') { steps { sh './mvnw -B -Dmaven.repo.local=.m2/repository clean verify' } }
        stage('Package')      { steps { sh './mvnw -B -Dmaven.repo.local=.m2/repository clean package -Pproduction -DskipTests' } }
        // TODO: Jacoco 100%, Trivy scan, Publish, Deploy (sesuaikan dengan server kelas)
    }
}
