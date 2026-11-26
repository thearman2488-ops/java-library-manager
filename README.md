# Java Library Manager

A new educational console project created for Arman Mulani with AI assistance.
No existing users, downloads, external contributors, or adoption are claimed.

## Features
- Add books with unique positive IDs
- List and search by title or author
- Issue and return books, with duplicate-action checks
- Persist catalog data in a local UTF-8 TSV file
- Reject invalid input and malformed catalog data

## Run
Requires JDK 11 or newer; no external dependencies.

```sh
java LibraryManager.java
```

Or compile and run:

```sh
javac LibraryManager.java
java LibraryManager
```

Choose options 1–6 in the menu. Data is saved as `books.tsv` in your current directory.
Run from the same directory each time to reuse the catalog.

## Scope
A learning project for Java classes, collections, exceptions, and file I/O.
It has no login, borrower tracking, concurrent-user support, or database.
Keep backups of valuable data. Storage errors stop the program.

## Contributing
Bug reports, documentation improvements, and small pull requests are welcome.
Describe how to reproduce a bug and the expected behavior. Never commit personal
catalog records or credentials.

## License
MIT; see LICENSE.
