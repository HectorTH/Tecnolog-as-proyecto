const express = require("express");
const cors = require("cors");
const userController = require("./controllers/user.controller");
const { verifyToken, requireAdmin } = require("./middlewares/auth.middleware");

const app = express();

app.use(cors());
app.use(express.json());

app.get("/api/users/test", (req, res) => {
  res.json({
    message: "UserService funcionando"
  });
});

app.get("/api/users/:idUsuario", verifyToken, userController.getProfile);

app.post("/api/users", verifyToken, requireAdmin, userController.registerUser);

app.put("/api/users/:idUsuario", verifyToken, userController.updateUser);

app.put("/api/users/:idUsuario/status", verifyToken, requireAdmin, userController.changeStatus);

const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
  console.log(`UserService corriendo en puerto ${PORT}`);
});