const express = require("express");
const collection = require("./config");
const app = express();
app.use(express.json());
const port = process.env.PORT | 3000;
let index = 0;

// CREATE
app.post("/create", async (req, res) => {
    const data = req.body;
    await collection.doc(index.toString()).set(data)
        .then(() => {
            console.log("created user");
            index++;
            res.status(201).send({msg: "created user"});
        })
        .catch(() => {
            console.log("error creating user");
            res.status(500).send("error creating user");
        });
});

// GET ALL
app.get("/", async (req, res) => {
    const snapshot = await collection.get();
    const list = snapshot.docs.map((doc) => ({id: doc.id, ...doc.data()}));
    res.status(200).send(list);
});

// GET ONE based on id
app.get("/:id", async (req, res) => {
    const id = req.params.id;
    var docRef = collection.doc(id);
    docRef.get()
        .then((doc) => {
            if (doc.exists) {
                console.log("Document data: ", doc.data());
                res.status(200).send(doc.data());
            } else {
                console.log("No such document!");
                res.status(404).send({msg: "No such document"});
            }
        }).catch((error) => {
        console.log("Error getting document: ", error);
        res.status(500).send({msg: "Cannot get document"});
    });
});

// UPDATE
app.post("/update/:id", async (req, res) => {
    const id = req.params.id;
    const data = req.body;
    await collection.doc(id).update(data).then(() => {
        console.log("success update");
        res.status(200).send({msg: "updated user"});
    }).catch(() => {
        console.log("error update");
        res.status(500).send({msg: "error updating user"});
    });
});

// DELETE ONE based on id
app.post("/delete/:id", async (req, res) => {
    const id = req.params.id;
    await collection.doc(id).delete().then(() => {
        console.log("success deleting");
        res.status(200).send({msg: "deleted user"});
    }).catch(() => {
        console.log("error deleting");
        res.status(500).send({msg: "error deleting user"});
    });
});

// START the server and listen on port
app.listen(port, () => {
    console.log(`listening on http://localhost:${port}`)
});