const express = require("express");
const cors = require("cors");
const authController = require("./controllers/auth.controller");

const app = express();

app.use(cors());
app.use(express.json());

app.get("/api/auth/test", (req, res) => {
  res.json({
    message: "AuthService funcionando"
  });
});

app.post("/api/auth/login", authController.login);

const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`AuthService corriendo en puerto ${PORT}`);
});