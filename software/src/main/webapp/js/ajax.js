
// $(document).ready(function ()
// {
//      isLoggedIn();
// });
// Show/hide additional fields for volunteer firefighters
function showAdditionalFields() {
    const userType = document.getElementById("userType").value;
    const firefighterFields = document.getElementById("firefighterFields");
    const termsAgreement = document.getElementById("termsAgreement");

    if (userType === "volunteer_firefighter") {
        firefighterFields.style.display = "block";
        termsAgreement.setAttribute("required", "required"); // Add required attribute
    } else {
        firefighterFields.style.display = "none";
        termsAgreement.removeAttribute("required"); // Remove required attribute
    }
}

//username rules are must be at least 8 long and never start with a number
function usernameRules() {
    let username = document.getElementById("username").value;
    if (username !== null) {
        if (username.length < 8) {
            let message = "Username must be at least 8 characters long!";
            return false;
        } else if (username.charAt(0).match(/[0-9]/)) {
            let message = "Username must not start with a number!";
            return false;
        } else {
            let message = "";
            return true;
        }
    } else {
        username = document.getElementById("value").value;
        if (username.length < 8) {
            let message = "Username must be at least 8 characters long!";
            return false;
        } else if (username.charAt(0).match(/[0-9]/)) {
            let message = "Username must not start with a number!";
            return false;
        } else {
            let message = "";
            return true;
        }
    }
}

//email rules are must be a valid email
function emailRules() {
    let email;
    if (document.getElementById("email")) {
        email = document.getElementById("email").value;
    }else{
        email = document.getElementById("value").value;
    }
    if (!email.includes("@")) {
        let message = "Email must be a valid email!";
        return false;
    } else {
        let message = "";
        return true;
    }
}


function firstNameRules() {
    let firstName;

    // Check if the field with id 'firstname' exists
    if (document.getElementById("firstname")) {
        firstName = document.getElementById("firstname").value;
    } else {
        // If not, use the 'value' field (assuming 'value' is the fallback)
        firstName = document.getElementById("value").value;
    }

    // Validate the first name
    if (firstName.length < 2 || firstName.length > 30) {
        let message = "First Name must be 2 - 30 characters long!";
        console.log(message);  // Log the message for debugging
        return false;
    } else if (firstName.match(/[0-9]/)) {
        let message = "First Name must not contain any numbers!";
        console.log(message);  // Log the message for debugging
        return false;
    } else {
        return true;  // Validation passed
    }
}

//last name rules are must be 2 - 30 characters long and not contain any numbers
function lastNameRules() {
    let lastName;
    if (document.getElementById("lastname")) {
        lastName = document.getElementById("lastname").value;
    } else {
        lastName = document.getElementById("value").value;
    }

    if (lastName.length < 2 || lastName.length > 30) {
        let message = "Last Name must be 2 - 30 characters long!";
        return false;
    } else if (lastName.match(/[0-9]/)) {
        let message = "Last Name must not contain any numbers!";
        return false;
    } else {
        let message = "";
        return true;
    }
}

//birthdate rules are must be a valid date from 1920/01/01 to 2011/12/31 and default option 1980/01/01
function birthdateRules() {
    let birthdate;
    if (document.getElementById("birthdate")) {
        birthdate = new Date(document.getElementById("birthdate").value);
    } else {
        birthdate = new Date(document.getElementById("value").value);
    }
    const minDate = new Date("1920-01-01");
    const maxDate = new Date("2024-12-31");
    if (birthdate < minDate || birthdate > maxDate) {
        let message = "Birth Date must be a valid date from 1920/01/01 to 2011/12/31!";
        return false
    } else {
        let message = "";
        return true;
    }
}

//afm must be 10 digits long
function afmRules() {
    const afm = document.getElementById("afm").value;
    if (afm.length !== 10) {
        let message = "AFM must be 10 digits long!";
        return false;
    } else {
        let message = "";
        return true;
    }
}

//telephone 10-14 digits long
function telephoneRules() {
    const telephone = document.getElementById("telephone").value;
    if (telephone.length < 10 || telephone.length > 14) {
        let message = "Phone Number must be 10-14 digits long!";
        return false;
    } else {
        let message = "";
        return true;
    }
}

// Toggle password visibility
function togglePassword(inputId) {
    const passwordInput = document.getElementById(inputId);
    passwordInput.type = passwordInput.type === 'password' ? 'text' : 'password';
}

// Validate password security and display real-time feedback
function validatePassword() {
    let password;
    if (document.getElementById("password")) {
        password = document.getElementById("password").value;
    }else{
        password = document.getElementById("value").value;
    }
    const confirmPassword = document.getElementById("confirmPassword").value;
    const passwordError = document.getElementById("passwordError");
    const passwordFormat = document.getElementById("passwordFormat");

    // Real-time password restrictions and strength
    let strengthMessage = 'Password must meet the following requirements:\n';
    let isStrong = true;

    // Prohibited sequences
    const prohibited = ["fire", "fotia", "ethelontis", "volunteer"];
    for (const word of prohibited) {
        const regex = new RegExp(word, "i");
        if (regex.test(password)) {
            strengthMessage += 'Cannot contain "fire", "fotia", "ethelontis", or "volunteer".\n';
            isStrong = false;
        }
    }

    // > 50% digits check
    const digitCount = password.replace(/\D/g, '').length;
    if (digitCount / password.length > 0.5) {
        strengthMessage += "Too many digits.\n";
        isStrong = false;
    }

    // > 50% same character check
    const charFrequency = {};
    for (let char of password) {
        charFrequency[char] = (charFrequency[char] || 0) + 1;
    }
    for (let char in charFrequency) {
        if (charFrequency[char] / password.length > 0.5) {
            strengthMessage += "Too repetitive.\n";
            isStrong = false;
        }
    }

    // General strength indicators
    const hasSymbol = /[!@#$%^&*]/.test(password);
    const hasUpperCase = /[A-Z]/.test(password);
    const hasLowerCase = /[a-z]/.test(password);
    const hasNumber = /[0-9]/.test(password);

    if (hasSymbol && hasUpperCase && hasLowerCase && hasNumber && isStrong) {
        strengthMessage = "Password is strong.";
    } else if (!isStrong) {
        strengthMessage += "Improvement needed.";
    } else {
        strengthMessage = "Password is medium.";
    }

    passwordFormat.textContent = strengthMessage;

    // Password match check
    if (password !== confirmPassword) {
        passwordError.textContent = "Passwords do not match";
    } else {
        passwordError.textContent = "";
    }
    if (hasSymbol && hasUpperCase && hasLowerCase && hasNumber && isStrong) {
        return true;
    } else if (!isStrong) {
    } else {
    }
}

// Final validation on form submission
function tryReg() {
    const birthdate = new Date(document.getElementById("birthdate").value);
    const age = new Date().getFullYear() - birthdate.getFullYear();
    const userType = document.getElementById("userType").value;
    const isPasswordValid = validatePassword();

    if (usernameRules() && emailRules() && firstNameRules() && lastNameRules() && birthdateRules() && afmRules() && telephoneRules() && isPasswordValid && age >= 18) {
        registerUser();
    }else{
        if (!usernameRules()) {
            alert("Username must be at least 8 characters long and never start with a number!");
        }else if (!emailRules()) {
            alert("Email must be a valid email!");
        }else if (!firstNameRules()) {
            alert("First Name must be 2 - 30 characters long and not contain any numbers!");
        }else if (!lastNameRules()) {
            alert("Last Name must be 2 - 30 characters long and not contain any numbers!");
        }else if (!birthdateRules()) {
            alert("Birth Date must be a valid date from 1920/01/01 to 2011/12/31!");
        } else if (!afmRules()) {
            alert("AFM must be 10 digits long!");
        }else if (!telephoneRules()) {
            alert("Phone Number must be 10-14 digits long!");
        } else {
            alert("Form not submitted successfully! check again");
        }
    }
}

// AJAX call for Address Verification
function loadDoc() {
    // Initialization
    const data = null;
    const address = document.getElementById("street").value + " " + document.getElementById("number").value + ", " + document.getElementById("city").value + ", " + document.getElementById("country").value;
    const xhr = new XMLHttpRequest();
    xhr.withCredentials = true;

    xhr.addEventListener('readystatechange', function () {
        if (xhr.readyState === 4 && xhr.status === 200) {
            JSON.parse(xhr.responseText); // Check if response is valid JSON
            document.getElementById("demo").textContent = xhr.responseText; // Display response
        }
    });


    xhr.open("GET", "https://forward-reverse-geocoding.p.rapidapi.com/v1/search?q=" + encodeURIComponent(address) + "&format=json&addressdetails=1&namedetails=0&accept-language=en&limit=5");
    xhr.setRequestHeader('x-rapidapi-key', '2899087912mshc149f6b9c12b1e6p1908cejsn3a1a09a97531');
    xhr.setRequestHeader('x-rapidapi-host', 'forward-reverse-geocoding.p.rapidapi.com');

    xhr.send(data);

    //show response
    document.getElementById("demo").textContent = "Loading...";


}

const x = document.getElementById("demo");

let map; // Declare the map variable outside of the function so it can be reused

function getLocation() {
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(showPosition);
    } else {
        x.innerHTML = "Geolocation is not supported by this browser.";
    }
}

function showPosition(position) {
    const latitude = position.coords.latitude;
    const longitude = position.coords.longitude;

    // Display latitude and longitude
    x.innerHTML = `Latitude: ${latitude}<br>Longitude: ${longitude}`;

    document.getElementById("latitude").value = latitude;
    document.getElementById("longitude").value = longitude;

    // Make the map container visible
    document.getElementById("mapdiv").style.display = "block";

    // Check if map is already initialized
    if (!map) {
        // Initialize map only once
        map = new OpenLayers.Map("mapdiv");
        map.addLayer(new OpenLayers.Layer.OSM());

        // Create markers layer
        const markers = new OpenLayers.Layer.Markers("Markers");
        map.addLayer(markers);

        // Add marker at user's location
        const lonLat = new OpenLayers.LonLat(longitude, latitude)
            .transform(
                new OpenLayers.Projection("EPSG:4326"), // from WGS 1984
                map.getProjectionObject() // to Spherical Mercator
            );

        const zoom = 16;
        markers.addMarker(new OpenLayers.Marker(lonLat));
        map.setCenter(lonLat, zoom);
    } else {
        // If map is already initialized, update center and marker position
        const lonLat = new OpenLayers.LonLat(longitude, latitude)
            .transform(
                new OpenLayers.Projection("EPSG:4326"),
                map.getProjectionObject()
            );

        map.setCenter(lonLat, 16);

        // Update marker position
        map.getLayersByName("Markers")[0].clearMarkers(); // Clear previous markers
        map.getLayersByName("Markers")[0].addMarker(new OpenLayers.Marker(lonLat));
    }
}


function createTableFromJSON(data) {
    var html = "<table><tr><th>Category</th><th>Value</th></tr>";
    for (const x in data) {
        var category = x;
        var value = data[x];
        html += "<tr><td>" + category + "</td><td>" + value + "</td></tr>";
    }
    html += "</table>";
    return html;

}


function getUser() {
    $.ajax({
        url: 'GetUser', // Servlet endpoint
        type: 'GET',
        success: function (response) {
            console.log("Raw Response:", response);

            // Construct the HTML for displaying the user information
            const userHtml = `
                <ul class="list-group">
                    <li class="list-group-item"><strong>Username:</strong> ${response.username}</li>
                    <li class="list-group-item"><strong>Email:</strong> ${response.email}</li>
                    <li class="list-group-item"><strong>First Name:</strong> ${response.firstname}</li>
                    <li class="list-group-item"><strong>Last Name:</strong> ${response.lastname}</li>
                    <li class="list-group-item"><strong>Birthdate:</strong> ${response.birthdate}</li>
                    <li class="list-group-item"><strong>Gender:</strong> ${response.gender}</li>
                    <li class="list-group-item"><strong>Job:</strong> ${response.job}</li>
                    <li class="list-group-item"><strong>AFM:</strong> ${response.afm}</li>
                    <li class="list-group-item"><strong>Country:</strong> ${response.country}</li>
                    <li class="list-group-item"><strong>Address:</strong> ${response.address}</li>
                    <li class="list-group-item"><strong>Latitude:</strong> ${response.lat}</li>
                    <li class="list-group-item"><strong>Longitude:</strong> ${response.lon}</li>
                    <li class="list-group-item"><strong>Telephone:</strong> ${response.telephone}</li>
                    <li class="list-group-item"><strong>Municipality:</strong> ${response.municipality}</li>
                    <li class="list-group-item"><strong>Prefecture:</strong> ${response.prefecture}</li>
                </ul>
            `;

            // Display the information in the #ajaxContent section
            $('#ajaxContent').html(userHtml);
        },
        error: function (xhr) {
            console.error("Error fetching user information:", xhr.responseText);
            $('#ajaxContent').html('<p class="text-danger">Failed to fetch user information. Please try again.</p>');
        }
    });
}



function createAdminIncident() {
    const data = {
        type: $('#incidentType1').val(),
        address: $('#incidentAddress').val(),
        description: $('#incidentDescription').val(),
        latitude: $('#incidentLatitude').val(),
        longitude: $('#incidentLongitude').val(),
        municipality: $('#incidentMunicipality').val(),
        prefecture: $('#incidentPrefecture').val(),
        danger: $('#incidentDanger').val(),
    };

    if (!data.type || !data.address || !data.description) {
        alert("Please fill in all mandatory fields (type, address, description).");
        return;
    }

    $.post('IncidentServlet', data, function (response) {
        alert(response.message || "Incident created successfully!");
        $('#createIncidentForm')[0].reset(); // Reset the form
    }).fail(function (xhr) {
        const error = JSON.parse(xhr.responseText);
        alert(error.error || "Failed to create the incident.");
    });
}


function loginPOST() {
    const xhr = new XMLHttpRequest();
    xhr.onload = function () {
        if (xhr.readyState === 4 && xhr.status === 200) {
            const response = JSON.parse(xhr.responseText);
            if (response.userType === "volunteer") {
                // Redirect to volunteer page
                window.location.href = "volunteer.html";
            } else if (response.userType === "admin") {
                // Redirect to admin page
                window.location.href = "admin.html";
            } else {
                // Redirect to the buttons.html page for regular users
                window.location.href = "buttons.html";
            }
        } else if (xhr.status !== 200) {
            // Display error if the login fails
            alert("Wrong Username or Password. Please try again.");
        }
    };

    const data = $('#loginForm').serialize(); // Serialize the form data for sending
    xhr.open('POST', 'Login'); // Update the endpoint if needed
    xhr.setRequestHeader('Content-type', 'application/x-www-form-urlencoded');
    xhr.send(data);
}


function initDB() {
    var xhr = new XMLHttpRequest();
    xhr.onload = function () {
        if (xhr.readyState === 4 && xhr.status === 200) {
              $("#ajaxContent").html("Successful Initialization");
        } else if (xhr.status !== 200) {
             $("#ajaxContent").html("Error Occured");
        }
    };

    xhr.open('GET', 'InitDB');
    xhr.setRequestHeader('Content-type','application/x-www-form-urlencoded');
    xhr.send();
}

function deleteDB() {
    var xhr = new XMLHttpRequest();
    xhr.onload = function () {
        if (xhr.readyState === 4 && xhr.status === 200) {
              $("#ajaxContent").html("Successful Deletion");
        } else if (xhr.status !== 200) {
             $("#ajaxContent").html("Error Occured");
        }
    };

    xhr.open('GET', 'DeleteDB');
    xhr.setRequestHeader('Content-type','application/x-www-form-urlencoded');
    xhr.send();
}

function registerUser() {
    let myForm = document.getElementById('registrationForm');
    let formData = new FormData(myForm);
    const data = {};
    formData.forEach((value, key) => (data[key] = value));
    var jsonData = JSON.stringify(data);

    var xhr = new XMLHttpRequest();
    xhr.onload = function () {
        console.log("Response status: " + xhr.status);
        console.log("Response text: " + xhr.responseText);
        if (xhr.readyState === 4 && xhr.status === 200) {
            var response = JSON.parse(xhr.responseText);
            if (response.success) {
                // Show a popup message and then redirect
                alert("Registration successful! Returning to the home page.");
                window.location.href = "index.html";
            } else {
                alert("Registration failed: " + response.message);
            }
        } else {
            alert("Request failed. Returned status of " + xhr.status + " Username or email or phone already exists!");
        }
    };

    console.log("Sending JSON Data: ", jsonData);
    xhr.open('POST', 'RegisterUser');
    xhr.setRequestHeader('Content-Type', 'application/json');
    xhr.send(jsonData);
}


function isLoggedIn() {
    var xhr = new XMLHttpRequest();
    xhr.onload = function () {
        if (xhr.readyState === 4 && xhr.status === 200) {
            $("#ajaxContent").html("Welcome again"+xhr.responseText);
        } else if (xhr.status !== 200) {
            $("#choices").load("buttons.html");
        }
    };
    xhr.open('GET', 'Login');
    xhr.send();
}

function logout(){
    var xhr = new XMLHttpRequest();
    xhr.onload = function () {
        if (xhr.readyState === 4 && xhr.status === 200) {
            alert('Logged out');
            window.location.href = "index.html";
        } else if (xhr.status !== 200) {
            alert('Request failed. Returned status of ' + xhr.status);
        }
    };
    xhr.open('POST', 'Logout');
    xhr.setRequestHeader('Content-type','application/x-www-form-urlencoded');
    xhr.send();
}

function sendMessage() {
    const recipient = $('#recipient').val();
    const content = $('#content').val();
    const incidentId = $('#incidentIdSend').val(); // Correct input for sending

    if (!incidentId || !content || !recipient) {
        alert("Please fill in all fields.");
        return;
    }

    const data = { recipient, content, incidentId };

    $.post('MessageServlet', data, function (response) {
        alert(response.message || "Message sent successfully!");
    }).fail(function () {
        alert("Failed to send the message.");
    });
}


function loadMessages() {
    // Fetch public messages or a summary of all messages
    $.get('MessageServlet', { recipient: 'public' }, function (data) {
        $('#messages').empty();

        if (data.length === 0) {
            $('#messages').append(`<li>No public messages found.</li>`);
        } else {
            data.forEach(message => {
                $('#messages').append(`
                    <li>
                        <strong>From:</strong> ${message.sender}<br>
                        <strong>To:</strong> ${message.recipient}<br>
                        <strong>Message:</strong> ${message.message}<br>
                        <strong>Incident ID:</strong> ${message.incident_id || 'N/A'}
                    </li>
                `);
            });
        }
    }).fail(function () {
        alert("Failed to load public messages.");
    });
}

function fetchIncidentMessages() {
    const incidentId = $('#viewIncidentId').val();

    if (!incidentId) {
        alert("Please enter an incident ID.");
        return;
    }

    $.get('MessageServlet', { incidentId }, function (data) {
        $('#messages').empty();
        $('#messageLog').show();
        $('#incidentDisplay').text(incidentId);

        if (data.length === 0) {
            $('#messages').append("<li>No messages found for this incident.</li>");
        } else {
            data.forEach(message => {
                $('#messages').append(`
                    <li>
                        <strong>From:</strong> ${message.sender}<br>
                        <strong>To:</strong> ${message.recipient}<br>
                        <strong>Message:</strong> ${message.message}<br>
                        <strong>Incident ID:</strong> ${message.incident_id || 'N/A'}
                    </li>
                `);
            });
        }
    }).fail(function (xhr) {
        const errorResponse = JSON.parse(xhr.responseText);
        alert(errorResponse.error || "An error occurred.");
        $('#messageLog').hide();
    });
}
function submitIncident() {
    const incidentType = $('#incidentType').val();
    const incidentAddress = $('#incidentAddress').val();
    const incidentDescription = $('#incidentDescription').val();
    const latitude = $('#incidentLatitude').val();
    const longitude = $('#incidentLongitude').val();
    const municipality = $('#incidentMunicipality').val();
    const prefecture = $('#incidentPrefecture').val();
    const danger = $('#incidentDanger').val();

    if (!incidentType || !incidentAddress || !incidentDescription) {
        alert("Please fill in all mandatory fields (type, address, description).");
        return;
    }

    const data = {
        type: incidentType,
        address: incidentAddress,
        description: incidentDescription,
        latitude: latitude,
        longitude: longitude,
        municipality: municipality,
        prefecture: prefecture,
        danger: danger,
    };

    $.post('IncidentServlet', data, function (response) {
        alert(response.message || "Incident reported successfully!");
        $('#incidentForm')[0].reset(); // Reset the form
    }).fail(function (xhr) {
        const error = JSON.parse(xhr.responseText);
        alert(error.error || "Failed to report the incident.");
    });
}


function submitGuestIncident() {
    const type = $('#incidentType').val();
    const address = $('#incidentAddress').val();
    const description = $('#incidentDescription').val();
    const telephone = $('#telephone').val(); // Get guest phone
    const municipality = $('#incidentMunicipality').val();
    const prefecture = $('#incidentPrefecture').val();
    const danger = $('#incidentDanger').val();
    const latitude = $('#incidentLatitude').val();
    const longitude = $('#incidentLongitude').val();

    if (!type || !address || !description || !telephone) {
        alert("Please fill in all required fields.");
        return;
    }

    const data = {
        type: type,
        address: address,
        description: description,
        latitude: latitude,
        longitude: longitude,
        municipality: municipality,
        prefecture: prefecture,
        danger: danger,
        telephone: telephone,
    };

    $.post('IncidentServlet', data, function (response) {
        alert(response.message || "Incident reported successfully!");
        $('#incidentForm')[0].reset();
    }).fail(function (xhr) {
        const error = JSON.parse(xhr.responseText);
        alert(error.error || "Failed to report the incident.");
    });
}


function loadRunningIncidents() {
    $.get('IncidentServlet', { action: 'getRunning' }, function (data) {
        $('#activeIncidentsList').show();
        $('#activeIncidents').empty();

        if (data.length === 0) {
            $('#activeIncidents').append('<li>No running incidents found.</li>');
        } else {
            data.forEach(incident => {
                $('#activeIncidents').append(`
                    <li>
                        <strong>ID:</strong> ${incident.incident_id} <br>
                        <strong>Type:</strong> ${incident.incident_type} <br>
                        <strong>Description:</strong> ${incident.description} <br>
                        <strong>Location:</strong> ${incident.address} <br>
                        <strong>Municipality:</strong> ${incident.municipality} <br>
                        <strong>Prefecture:</strong> ${incident.prefecture} <br>
                        <strong>Danger Level:</strong> ${incident.danger || 'N/A'} <br>
                    </li>
                    <hr>
                `);
            });
        }
    }).fail(function (xhr) {
        const error = JSON.parse(xhr.responseText);
        alert(error.error || "Failed to load running incidents.");
    });
}

function loadIncidentsForAdmin() {
    $.get('IncidentServlet', { action: 'getAll' }, function (data) {
        $('#incidentEditor').show();
        $('#incidentList').empty();

        if (data.length === 0) {
            $('#incidentList').append('<li>No incidents found.</li>');
        } else {
            data.forEach(incident => {
                $('#incidentList').append(`
                    <li>
                         <strong>ID:</strong> ${incident.incident_id} <br>
                        <strong>Type:</strong> ${incident.incident_type} <br>
                        <strong>Description:</strong> ${incident.description} <br>
                        <strong>Location:</strong> ${incident.address} <br>
                        <strong>Latitude:</strong> ${incident.latitude} <br>
                        <strong>Longitude:</strong> ${incident.longitude} <br>
                        <strong>Municipality:</strong> ${incident.municipality} <br>
                        <strong>Prefecture:</strong> ${incident.prefecture} <br>
                        <strong>Status:</strong> ${incident.status} <br>
                        <strong>Danger Level:</strong> ${incident.danger || 'N/A'} <br>
                        <strong>Vehicles:</strong> ${incident.vehicles || 'N/A'} <br>
                        <strong>Firemen:</strong> ${incident.firemen || 'N/A'} <br>
                        <strong>Final Result:</strong> ${incident.finalResult || 'Pending'} <br>
                    
                    </li>
                    <hr>
                `);
            });
        }
    }).fail(function () {
        alert("Failed to load incidents.");
    });
}
function updateIncident() {
    const incidentId = $('#incidentId').val(); // Or however you pick the ID
    const incidentType = $('#incidentType').val();
    const description = $('#description').val();
    const status = $('#status').val();
    const vehicles = $('#vehicles').val();
    const firemen = $('#firemen').val();
    const finalResult = $('#participantComment').val();
    // Using finalResult as the "comment" for participants.

    if (!incidentId) {
        alert("Incident ID is required.");
        return;
    }

    const data = {
        incident_id: parseInt(incidentId),
        incident_type: incidentType,
        description: description,
        status: status,
        vehicles: parseInt(vehicles),
        firemen: parseInt(firemen),
        finalResult: finalResult
    };

    $.ajax({
        url: 'IncidentServlet',
        type: 'PUT',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function (response) {
            alert(response.message || "Incident updated successfully!");
            // Optionally clear or refresh
        },
        error: function (xhr) {
            const error = JSON.parse(xhr.responseText);
            alert(error.error || "Failed to update the incident.");
        }
    });
}

function updateIncidentField() {
    const incidentId = document.getElementById('singleIncidentId').value;
    const field = document.getElementById('incidentField').value;
    const newValue = document.getElementById('newValue').value;
    const participantComment = document.getElementById('participantComment').value; // Get the comment


    if (!incidentId || !field || !newValue) {
        alert("Please fill out Incident ID, Field, and a New Value.");
        return;
    }

    // Build the query string
    const queryParams =
        '?incidentId=' + encodeURIComponent(incidentId) +
        '&field=' + encodeURIComponent(field) +
        '&value=' + encodeURIComponent(newValue) +
        '&participantComment=' + encodeURIComponent(participantComment); // Add comment

    $.ajax({
        url: 'IncidentServlet' + queryParams,
        type: 'PUT',
        success: function(response) {
            if (response.success) {
                alert(response.message || "Incident updated successfully.");
            } else {
                alert(response.error || "Failed to update incident.");
            }
        },
        error: function(xhr) {
            try {
                const err = JSON.parse(xhr.responseText);
                alert(err.error || "Error updating incident.");
            } catch (e) {
                alert("Request failed.");
            }
        }
    });
}


function updateUser() {
    const data = $('#updateForm').serialize();

    // Validate the input fields based on the key being updated
    if (data.includes("password")) {
        if (!validatePassword()) {
            alert("Password must meet the following requirements:\n" +
                "Password must contain at least one uppercase letter, one lowercase letter, one number, and one symbol.\n" +
                "Password must not contain 'fire', 'fotia', 'ethelontis', or 'volunteer'.\n" +
                "Password must not be too repetitive or contain too many digits.");
            return;
        }
    } else if (data.includes("birthdate")) {
        if (!birthdateRules()) {
            alert("Birth Date must be a valid date from 1920/01/01 to 2011/12/31!");
            return;
        }
    } else if (data.includes("firstname")) {
        if (!firstNameRules()) {
            alert("First Name must be 2 - 30 characters long and not contain any numbers!");
            return;
        }
    } else if (data.includes("lastname")) {
        if (!lastNameRules()) {
            alert("Last Name must be 2 - 30 characters long and not contain any numbers!");
            return;
        }
    } else if (data.includes("email")) {
        if (!emailRules()) {
            alert("Email must be a valid email!");
            return;
        }
    } else if (data.includes("height")) {
        if (!heightRules()) {
            alert("Height must be a positive number and less than 300 cm!");
            return;
        }
    } else if (data.includes("weight")) {
        if (!weightRules()) {
            alert("Weight must be a positive number and less than 500 kg!");
            return;
        }
    } else if (data.length === 0) {
        alert("No changes made!");
        return;
    }

    // Make an AJAX call to update the user or volunteer data
    $.ajax({
        url: 'UpdateUser',
        type: 'POST',
        data: data,
        success: function (response) {
            $("#ajaxContent").html("Update successful!");
        },
        error: function (xhr) {
            $("#ajaxContent").html("Error: " + xhr.responseText);
        }
    });
}

// Validation functions
function heightRules() {
    const height = parseFloat(document.getElementById("value").value);
    return !isNaN(height) && height > 0 && height < 300;
}

function weightRules() {
    const weight = parseFloat(document.getElementById("value").value);
    return !isNaN(weight) && weight > 0 && weight < 500;
}

function loadActiveIncidents() {
    $.get('IncidentServlet', { action: 'getRunning' }, function (data) {
        $('#volunteerIncidentsList').show();
        $('#volunteerIncidents').empty();

        if (data.length === 0) {
            $('#volunteerIncidents').append('<li>No active incidents found.</li>');
        } else {
            data.forEach(incident => {
                $('#volunteerIncidents').append(`
                    <li>
                        <strong>Type:</strong> ${incident.incident_type} <br>
                        <strong>Description:</strong> ${incident.description} <br>
                        <strong>Location:</strong> ${incident.address} <br>
                        <button class="button" onclick="joinIncident(${incident.incident_id})">Join Incident</button>
                    </li>
                `);
            });
        }
    }).fail(function () {
        alert("Failed to load active incidents.");
    });
}
function loadOpenSlots() {
    $.get('VolunteerParticipationServlet', function (data) {
        $('#volunteerIncidentsList').show();
        $('#volunteerIncidents').empty();

        if (data.length === 0) {
            $('#volunteerIncidents').append('<li>No open slots available.</li>');
        } else {
            data.forEach(slot => {
                $('#volunteerIncidents').append(`
                    <li>
                        <strong>Incident ID:</strong> ${slot.incident_id} <br>
                        <strong>Volunteer Type:</strong> ${slot.volunteer_type} <br>
                        <button class="button" onclick="joinSlot(${slot.participant_id})">Join</button>
                    </li>
                `);
            });
        }
    }).fail(function () {
        alert("Failed to load open slots.");
    });
}

function joinSlot(participantId) {
    $.post('VolunteerParticipationServlet', { participantId }, function (response) {
        alert(response.message || "Slot accepted successfully!");
        loadOpenSlots(); // Refresh the list
    }).fail(function (xhr) {
        const error = JSON.parse(xhr.responseText);
        alert(error.error || "Failed to join slot.");
    });
}



function askChatGPT() {
    const userQuestion = document.getElementById("userQuestion").value;

    if (!userQuestion) {
        alert("Please enter a question.");
        return;
    }

    // Send the question to the ChatGPT servlet
    $.post('ChatGPTServlet', { question: userQuestion }, function (response) {
        // Display the response from ChatGPT
        document.getElementById("responseText").textContent = response.answer;
    }).fail(function (xhr) {
        alert("Failed to get a response from ChatGPT. Please try again.");
        console.error(xhr.responseText);
    });
}
function loadStatistics() {
    $.ajax({
        url: 'StatisticsServlet',
        type: 'GET',
        success: function (data) {
            renderCharts(data);
        },
        error: function () {
            alert("Failed to fetch statistics.");
        }
    });
}

function renderCharts(data) {
    google.charts.load('current', { packages: ['corechart'] });
    google.charts.setOnLoadCallback(function () {
        drawIncidentTypeChart(data.incidentTypes);
        drawUserTypeChart(data.userStats);
        drawVehiclesFiremenChart(data.vehiclesFiremen);
    });
}

function drawIncidentTypeChart(incidentTypes) {
    const data = new google.visualization.DataTable();
    data.addColumn('string', 'Incident Type');
    data.addColumn('number', 'Count');
    incidentTypes.forEach(item => data.addRow([item.type, item.count]));

    const options = { title: 'Incidents by Type', pieHole: 0.4 };
    const chart = new google.visualization.PieChart(document.getElementById('incidentTypeChart'));
    chart.draw(data, options);
}

function drawUserTypeChart(userStats) {
    const data = new google.visualization.DataTable();
    data.addColumn('string', 'Type');
    data.addColumn('number', 'Count');
    userStats.forEach(item => data.addRow([item.type, item.count]));

    const options = { title: 'Users and Volunteers', legend: { position: 'bottom' } };
    const chart = new google.visualization.ColumnChart(document.getElementById('userTypeChart'));
    chart.draw(data, options);
}

function drawVehiclesFiremenChart(vehiclesFiremen) {
    const data = new google.visualization.DataTable();
    data.addColumn('string', 'Category');
    data.addColumn('number', 'Count');
    data.addRow(['Vehicles', vehiclesFiremen.totalVehicles]);
    data.addRow(['Firemen', vehiclesFiremen.totalFiremen]);

    const options = { title: 'Vehicles and Firemen', legend: { position: 'bottom' } };
    const chart = new google.visualization.BarChart(document.getElementById('vehiclesFiremenChart'));
    chart.draw(data, options);
}
function requestSlots() {
    const incidentId = $('#incidentIdv').val();
    const volunteerType = $('#volunteerType').val();
    const slotCount = $('#slotCount').val();

    if (!incidentId || !volunteerType || !slotCount) {
        alert("All fields are required.");
        return;
    }

    $.post('AdminSlotServlet', { incidentId, volunteerType, slotCount }, function (response) {
        alert(response.message || "Slots requested successfully!");
        $('#requestSlotsForm')[0].reset();
    }).fail(function (xhr) {
        const error = JSON.parse(xhr.responseText);
        alert(error.error || "Failed to request slots.");
    });
}
