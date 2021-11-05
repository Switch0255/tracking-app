var slider = document.getElementById("anzahl");
var output = document.getElementById("anzahl-value");
output.innerHTML = slider.value;
var lng = document.getElementById("lng");
var lat = document.getElementById("lat");
var result = document.getElementById("result");

var points = [];

slider.oninput = function() {
    output.innerHTML = this.value;
}

function testResults (form) {
    lng = form.lng.value;
    lat = form.lat.value;
    points.push({"longitude": lng, "langitude":lat});

    for (let i = 0; i < slider.value; i++) {
        lng = lng * Math.floor(Math.random() * 10) * 0.2;
        lat = lat * Math.floor(Math.random() * 10)  * 0.1;
        points.push({"longitude": lng, "langitude":lat});
    }
    console.log(points);
}