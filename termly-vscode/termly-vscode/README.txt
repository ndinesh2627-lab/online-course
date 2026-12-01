Termly - Online Course Registration (Java Servlets + JDBC + MySQL)

Layout
  pom.xml                      Maven build (all libraries are declared here)
  src/main/java/termly/        servlets, DAOs, filter
  src/main/webapp/index.html   the web page (calls the servlets with fetch)
  sql/schema.sql, seed.sql     database
  deploy.bat                   build + deploy to Tomcat 10.1

Run
  1. MySQL: run sql/schema.sql then sql/seed.sql, and create the 'termly' user (see the guide).
  2. Edit the three values at the top of deploy.bat.
  3. In the VS Code terminal:  .\deploy.bat
  4. Open http://localhost:8080/termly/
