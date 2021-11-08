let map;
let giessen = {lat: 50.584, lng: 8.678};

function initMap() {
    map = new google.maps.Map(document.getElementById("map"), {
        center: giessen,
        zoom: 12,
        streetViewControl: false,
    });
}