TAG=$1
REPO=$2
POM_VERSION=0.0.1

mvn -B dependency:purge-local-repository clean install -DskipTests

sudo docker rmi --force "$TAG"
sudo docker build --no-cache -t "$TAG" --build-arg artifactid=$REPO  --build-arg version=$POM_VERSION .