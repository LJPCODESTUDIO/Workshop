# Campus Workshop Booking System

This is a simple program that allows students to keep track of campus workshops and for campus administrators to track the number of students attending them. It was created for CPRO 2221 at RDP.

## Setup for Development

This project requires minimum Java 17 to be installed. As well as a MySQL server setup and running. To setup this project for development or testing, follow these steps.

1. Clone the github project either by using Git or by clicking `Code` and then `Download ZIP`.
   - If downloading the ZIP, export the file to an empty folder.
2. Locate the `setup_database.sql` in the `/resources/db/` folder and run it using a MySQL account with the permissions to create databases and users.
    - This file creates a database and user titled `campusworkshop`, which are the defaults defined in the `application.properties`. For most situations, this will work fine. See the section for `Configuration` if you want to change these.
3. Open the root project folder in your IDE and run the project.

No production builds are provided for the project and it is not considered production ready. If you intend to use this project for production purposes anyway, be sure to delete all database entries and update the database credentials.

## Configuration

Configuration is done using the `application.properties` file. A table of configuration options is detailed below.

|Name|Description|Default Value|
|---|---|---|
|server.port|The port that the application uses|8080|
|spring.datasource.url|The url to the MySQL database|jdbc:mysql://localhost:3306/campusworkshop|
|spring.datasource.username|The username of the MySQL user used to connect to the database|campusworkshop|
|spring.datasource.password|The password for the MySQL user used to connect to connect to the database|workshop123|


## Demo Accounts

|Name   |Email   |Role   |Password|
|---|---|---|---|
|John Admin|john@admin.com|Admin|admin123|
|Joe Schmoe|joe@schmoe.com|Student|joe123|
|Sally May|sally@may.com|Student|sally123|
