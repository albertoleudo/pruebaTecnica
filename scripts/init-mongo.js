const dbName = typeof db !== 'undefined' && db.getName ? db.getName() : 'btg';
print(`Using DB: ${dbName}`);

const mydb = db.getSiblingDB(dbName);

try {
  mydb.createCollection("funds", {
    validator: {
      $jsonSchema: {
        bsonType: "object",
        required: ["name", "minAmount", "category"],
        properties: {
          name: { bsonType: "string", description: "Nombre del fondo (string, requerido)" },
          minAmount: { bsonType: ["int","long","double"], description: "Monto mínimo (number, requerido)" },
          category: { bsonType: "string", description: "Categoría (string, requerido)" },
        }
      }
    },
    validationLevel: "moderate"
  });
  print("Collection 'funds' creada.");
} catch (e) {
  print("La colección 'funds' posiblemente ya existe: " + e);
}

try {
  mydb.createCollection("accounts", {
    validator: {
      $jsonSchema: {
        bsonType: "object",
        required: ["name", "balance"],
        properties: {
          name: { bsonType: "string" },
          email: { bsonType: ["string","null"] },
          phone: { bsonType: ["string","null"] },
          balance: { bsonType: ["int","long","double"], description: "Saldo de la cuenta" },
          linkedFunds: {
            bsonType: "array",
            items: {
              bsonType: "object",
              required: ["fundId","linkedAmount","subscribedAt"],
              properties: {
                fundId: { bsonType: "string" },
                linkedAmount: { bsonType: ["int","long","double"] },
                subscribedAt: { bsonType: "date" }
              }
            }
          }
        }
      }
    },
    validationLevel: "moderate"
  });
  print("Collection 'accounts' creada.");
} catch (e) {
  print("La colección 'accounts' posiblemente ya existe: " + e);
}

try {
  mydb.createCollection("transactions", {
    validator: {
      $jsonSchema: {
        bsonType: "object",
        required: ["accountId","fundId","type","amount","timestamp"],
        properties: {
          accountId: { bsonType: "string" },
          fundId: { bsonType: "string" },
          type: { bsonType: "string", description: "SUBSCRIBE | UNSUBSCRIBE" },
          amount: { bsonType: ["int","long","double"] },
          timestamp: { bsonType: "date" },
          notificationMethod: { bsonType: ["string","null"] }
        }
      }
    },
    validationLevel: "moderate"
  });
  print("Collection 'transactions' creada.");
} catch (e) {
  print("La colección 'transactions' posiblemente ya existe: " + e);
}

try {
  mydb.funds.createIndex({ name: 1 }, { unique: true, name: "idx_funds_name" });
  mydb.accounts.createIndex({ email: 1 }, { unique: true, sparse: true, name: "idx_accounts_email" });
  mydb.accounts.createIndex({ "linkedFunds.fundId": 1 }, { name: "idx_accounts_linkedFunds_fundId" });
  mydb.transactions.createIndex({ accountId: 1, timestamp: -1 }, { name: "idx_tx_account_ts" });
  mydb.transactions.createIndex({ fundId: 1 }, { name: "idx_tx_fundId" });
  print("Índices creados.");
} catch (e) {
  print("Error creando índices: " + e);
}

const existingFundsCount = mydb.funds.countDocuments({});
if (existingFundsCount === 0) {
  const funds = [
    { _id: "1", name: "FPV_BTG_PACTUAL_RECAUDADORA", minAmount: 75000, category: "FPV" },
    { _id: "2", name: "FPV_BTG_PACTUAL_ECOPETROL", minAmount: 125000, category: "FPV" },
    { _id: "3", name: "DEUDAPRIVADA", minAmount: 50000, category: "FIC" },
    { _id: "4", name: "FDO-ACCIONES", minAmount: 250000, category: "FIC" },
    { _id: "5", name: "FPV_BTG_PACTUAL_DINAMICA", minAmount: 100000, category: "FPV" }
  ];
  mydb.funds.insertMany(funds);
  print("Inserted sample funds.");
} else {
  print("Funds ya contienen documentos, no se insertaron ejemplos.");
}

print("Script completo.");
