set -e
MONGO_URI=${1:-"mongodb://localhost:27017"}
DBNAME=${2:-"btg"}

echo "Ejecutando init-mongo.js contra ${MONGO_URI}/${DBNAME}"
mongosh "${MONGO_URI}/${DBNAME}" --file "$(dirname "$0")/init-mongo.js"
