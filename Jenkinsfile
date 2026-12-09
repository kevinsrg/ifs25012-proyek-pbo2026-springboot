pipeline {
    agent any
    stages {
        stage('Build & Test') { steps { sh './mvnw -B clean verify' } }
        stage('Package')      { steps { sh './mvnw -B clean package -Pproduction -DskipTests' } }
        // TODO: Jacoco 100%, Trivy scan, Publish, Deploy (sesuaikan dengan server kelas)
    }
}
