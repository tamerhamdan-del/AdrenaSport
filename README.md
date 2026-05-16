# AdrenaSport

Java desktop application for smart sports retail management.

## Project contents

- Java source code in `src/`
- NetBeans project files in `nbproject/`
- Database setup scripts:
  - `database_setup_adrenasport.sql`
  - `database_setup_adrenasport_clean.sql`

## Database configuration

The application reads database settings from Java system properties or environment variables:

- `ADRENASPORT_DB_URL`
- `ADRENASPORT_DB_USER`
- `ADRENASPORT_DB_PASSWORD`

If no override is provided, it uses a local MySQL database:

- URL: `jdbc:mysql://localhost:3306/adrenasport_smart_sports_retail_management_system`
- User: `root`
- Password: empty

## Running the project

1. Create the database using one of the SQL setup files.
2. Open the project in NetBeans.
3. Configure the database credentials if needed.
4. Run the application.
