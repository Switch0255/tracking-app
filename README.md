# Softwaretechnik - Projekt

## GPS Vehicle Tracking

**Gruppe 10:** Marc Böger, Marlon Drolsbach, Bastian Röth, Sujaya Shrestha

**Dozent:** Prof. Dr.-Ing. Seyed Eghbal Ghobadi

# Softwaretechnik - Projekt

## GPS Vehicle Tracking

**Gruppe 10:** Marc Böger, Marlon Drolsbach, Bastian Röth, Sujaya Shrestha

**Dozent:** Prof. Dr.-Ing. Seyed Eghbal Ghobadi

Geräte anhand ihrer GPS-Daten auf einer Karte lokalisieren.

Android App Teil (GPS Daten Erfassung)

Introduction
This file is the documentation of the android app GPSTrack that can be downloaded from GIT. This document contains the user manual for the end-users, the explanation of the source code for developers and explanatory diagrams for the developers and the stakeholder.
GPSTrack.apk is an android app developed for tracking of the location data of an android device for the project of ‘Softwaretechnik Projekt’ Module supervised by Prof. Dr. Ghobadi of the MNI Department of Technische Hochschule Mittelhessen. The app is one part of the whole project which sends the location data to a database. The data in the database is then processed by the webapp for the admin to track the device in realtime. 
Usermanual
The user manual of the app for the end user.
Installation
The .apk file needed for the installation of the program can be found here. To install the app, download the .apk file and store it in an android device. Tap on the file and select install anyway.
If prompted by the google services, select install anyway.
As long as the file is not corrupt and from the link given above, it should give any errors.
Login
When the app is started, the user is welcomed by the login page. In the login page, only a text field and a login button can be found. The registration of the user is can only be done though the webapp. User can enter an ID and click on login button to login. Perquisites for login are the validity of the ID which the app needs to check in the database. If the ID cannot be validated, the user will be notified of the error with a Toast message of “FAILED TO LOGIN”.  To connect to the database, the app needs an internet connection. If the device or the app has no internet connection, a Toast message of “INTERNET NOT AVAILABLE” will be shown on the screen. 
Once the login has been validated successfully, the ID is saved internally for future login. Thus, the user must not login every time the app is launched. The ID can be removed via the Logout button in the home page of the app.
 	 	 


Permissions
The app needs following permission of the function as intended. 
1.	Precise Location
This permission grants the app the access to the precise user location. Without this permission the app will not be able to send precise location to the database. The app will prompt the user to switch to Precise Location if not selected. The user will be made known in the UI if this permission has been granted or not.

2.	Background Location
This permission serves to send the data once the ‘Start’ button has been pressed and the app can be sent to the background. Without this permission, the app will not start sending the data to the database. The user will be made known in the UI if this permission has been granted or not.
Since android 12, the user must give this permission explicitly in the settings app. 

3.	Internet
This permission is implicitly given to the app by android. This permission grants the app with access to the internet services of the device. 

4.	Foreground Service
This permission is implicitly given to the app by android. This permission allows the app to function even if the app is closed or the device is locked, the App will keep collecting the location data in the background and if the internet connection is available, send the data to the database.
  				 


Permisssion can be checked in the UI and refreshed via the ‘Refresh Permission’ Button in the UI.

MainActivity
MainActivity is the main page of the app which the user shown when the login has been validated. 
Buttons
In the main activity the user can find four buttons.
1.	Logout
Logout button is used to logout from the ID the app is currently using. This will navigate the user back to the login screen. If the service is running, pressing this button will stop the service and logout. The internally save ID will also be removed and the user must reenter an valid ID to login.

2.	Refresh Permissions
This button refreshes the UI the show the status current permission required by the app as “GRANTED” or “DENIED”. 
For android version up to 10 
The user will be prompted for required permission every time the button is pressed.
For android version greater than 10
The user will only be prompted once. 
Once denied, the user must explicitly give the app the permission in the ‘Settings’.

3.	Start
This will start the service which will send the location data to the database. The app will check if the permissions are granted and if the internet connection to connect to the database initially is available or not. If any of the stated conditions are not met, the service will not start. The User will be shown a Toast message “INTERNET NOT AVAILABLE”, “FINE LOCATION PERMISSION DENIED” or “BACKGROUND LOCATION PERMISSION DENIED” depending on the circumstance. 

Once the service has started the app can be sent to background. The user will be made known of the tracking in the notification bar which cannot be removed until the stop button has been pressed and the service has been stopped. The tracking will be done even when the device is locked. 
If the app is terminated internally due to memory error, the service will restart automatically. 

4.	Stop
The stop button will stop the service and stop the transmission of the data to the database. The notification will be removed once the service has been terminated. 
Status Information:
The UI in the MainActivity has 3 Information sections. 
1.	ID Section : Shows the current ID in Use.
2.	Location Section : Shows the current Latitude and Longitude position of the device
3.	Permissions Section : Shows the permission status of the app.
 		 

Handling of exceptional cases
Exceptional cases are the circumstances where the standard operations are not possible due to different reasons. The exceptional cases the app can encounter that are handled are as follows:
1.	Permissions Denied:
a.	Before
The service will not start if the permissions are not given to the app by the user.
b.	During
The service will stop and not send data to the database
2.	GPS Turned off
a.	Before
The service will start but no data will be sent. The ‘Latitude’ and ‘Longitude’ area of the UI will show “Location not available”
b.	During
The service will not send the data until the GPS is turned on.
	Note: If a SIM-Card is not in the device, the device may not have a GPS Position.
3.	Internet connection unavailability
a.	Before
The service will not start, and the login will not function.
b.	During
The location data will be saved internally, and the data will be sent to the database when an internet connection is available.

Future Developments
1.	In-App Debugging
2.	Double Login Prevention
3.	Check for Geofence in Database
4.	Login into Different Database (To make the app a COTS)

Documentation for Developers
This section is for developer to show how the app is built.
Activity and Classes
There are two Activities made for this Program. They are LoginActivity and MainActivity. There are four Classes. They are AppService, FirebaseConnectivity, LightLocation and Utils. The Activity and Classes will be explained further. For more Elaborate Explanations for each method and variables, please read comments in the source code.
1.	Utils
Utils is a public Class which contains the utilities or immutable variables that can be used by any other classes of the program. 
There variables include a Code for each of the permissions needed by the app, Values for intervals, Notification Channel IDs and Titles. Utils class also contains a HashMap ERROR_CODE which contains the ID number and their corresponding String which can be used to alert the developer, or the user which condition are met.

Utils class serves to completely prevent the use of variables in the other classes so each variable can be changes in this class and the developer has an overview of all the variables in the project.

Some important variables are :
Variable Name				Type	Meaning
DATABASE_NAME				String	Name of the database
DATABASE FIELD				String	Table in the database
PERMISSION_FINE_LOCATION_CODE		int	Permission code for precise location
PERMISSION_COARSE_LOCATION_CODE		int	Permission code for location
PERMISSION_BACKGROUND_LOCATION		int	Permission code for background location tracking
GPS_ERROR_CODE				int	Code for error in GPS
INTERNET_NOT_AVAILABLE			int	Unavailability of Internet Connection
DEFAULT_INTERVAL			int	Default time interval for location update(ms)
DEFAULT_FAST_INTERVAL			int	Default shortest time interval for location update (ms)
NOTIFICATION_CHANNEL_ID_SERVICE		String	ID for the notification for service
FOREGROUND_SERVICE_ID			int	ID for service
LOGIN					String	ID for SharedPreferences for login

2.	LightLocation
LightLocation is a class that serves to save the location data (Longitude and Latitude) with time as an Object. 

3.	FirebaseConnectivity
This class is the bridge to connect to the Firebase Database

4.	AppService
AppService is a Service Class that is provided by android to create a service which can be used to push the task of the app to the background (in this case). The purpose of this class is to send the location data to the database using service. The location data is provided by FusedLocationProviderClient class. The Location data is saved in an ArrayList object. A new Location data is set to be updated every ‘DEFAULT_INTERVAL’ millisecond (see Utils).

The onStartCommand method is set to return START_STICKY which make the service restart automatically when it is terminated due to memory errors.

5.	LoginActivity
The LoginActivity contain one button for login, one EditText for input for ID and a SharedPreferences Object for storing the ID internally which can also be called by other Activities (MainActivity)

The login button checks the availability of the internet connection via a ConnectivityManager object provided by android. Login will only done when the network has a capable internet and provides the access to the app. If the app does not have internet capability the method to show a toast with message from ERROR_CODE (utils) with a LOGIN_ERROR_CODE (Utils) will be called. 

The login method is called inside the login button onClick Listeneter which will return the and show the toast of LOGIN_ERROR if the input in the edittext is null, empty or if the ID cannot be validated in the FIreaseConnectivity.

Once the login is successful, the ID is saved in the sharedPreferances and an intent is created to start the MainActivity. Once the MainActivity intent is started, finish() is called in the LoginActivity to terminate the LoginActivtiy so that the user cannot go back to this Activity by pressing the back button.

6.	MainActivity
MainActivity is the main class of the Program. When the App is started, the MainActivity is started at first. The ID in SharedPreferances are called and validated. If the validation of the ID is not possible, the LoginActivity is started and finish() is called in MainActivtiy. 
onCreate method in the main activity initializes the all the TextView, Button, FusedLocationProviderClient, LocationRequest, LocationCallback and Location objects.

onRequestPermissionResult handels the reply from the user when prompted for permissions. Logout() Method remove the saved ID from sharedPreferances and starts LoginActivity with an intent and a finish() is called in the MainActivity. 
startService() method starts the service from the AppService class.
stopService() stops the service of AppService class.
checkPermissions() checks the permission for the app and prompts the user for the permissions.

Drawables and Icons
Default icons provided by android is used for the icons.
XML files
The XML Files contain the layout for the Activites (LoginActivity and MainActivity). The Textview and button are all related to the next one to make sure that moving the Position of one TextView dynamically moves the positions of other textviews that are dependent.

UML
Class Diagram has been added in Git
