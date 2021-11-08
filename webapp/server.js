const express = require('express');
const app = express();
const port = process.env.Port || 3000;

app.use(express.static("public"));
app.use(express.urlencoded({extended: true}));
app.use(express.json());

app.listen(port, ()=> {
    console.log(`listening on http://localhost:${port}`);
});
