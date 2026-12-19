# How to use the Library Book Finder

You give the program a book title and it tells you which shelf the book is on, how to walk there, where it sits on the shelf and whether a copy is free to borrow.

## Running it

Open a terminal in the `LibraryBookFinder` folder. With JDK 22 or newer you can run the source directly:

```
java src/Main.java
```

On an older JDK (11 to 21), compile first:

```
javac src/*.java
java -cp src Main
```

The first line you see is the map check, followed by the menu. The library layout (see "Seeing the layout" below) is printed at the top of the menu every time it appears:

```
Map check passed: no pathway crosses a shelf row.

=========================================
       CAMPUS LIBRARY BOOK FINDER
            Group 3 - ASD FP
=========================================
--- Library layout ---
Library
+-- Fiction
...
-----------------------------------------
 1. Find a book
 2. Browse a category (sorted shelf list)
 3. Exit
-----------------------------------------
Choose:
```

Type 1, 2 or 3 and press Enter. Anything else gets an error message and the menu comes back.

## Finding a book

Choose 1. You'll be asked for a category, a title and where you're starting from.

The category is Fiction, Science or Computing, in any case. For the title, capitals don't matter and a leading "The", "A" or "An" is skipped, so `hobbit` finds The Hobbit. You do need the full title though: `dune mess` won't find Dune Messiah. For the starting point, just press Enter if you're at the Entrance, or type a stop like `Junction A` or `Aisle 2-3`. A wrong category or location makes the program print the valid options and ask again.

Searching for Dune from the Entrance looks like this:

```
Category (Fiction, Science, Computing): Fiction
Book title: Dune
Starting location [Entrance]:

-----------------------------------------
[1] Shelf    : Fiction > A-F > Back (D-F)   (first letter: D)
    Title    : Dune
[2] Walk to  : Aisle 2-1  (also serves Science A-F Front)
    Route    : Entrance -> Junction A -> Aisle 2-1
               Entrance -> Junction A  : 20 s
               Junction A -> Aisle 2-1 : 10 s
               Total walking time      : 30 s
[3] On shelf : position 2 of 5, between "Dracula" and "Dune Messiah"
    Copies   : FIC-002   Borrowed
               FIC-009   Available
               2 copies, 1 available
-----------------------------------------
```

Line [1] says Dune is on the Fiction A-F shelf, on the back side, which holds titles starting D to F. Line [2] is the aisle stop you walk to and the shortest route there, with the time for each step. Aisle 2-1 also faces the front of the Science A-F shelf, which is why that's mentioned. Line [3] gives the book's place among the others on that side (they're in alphabetical order) and lists every copy. Here one copy is out and the other is on the shelf.

If you pick the wrong category but the book exists somewhere else, the program tells you where and asks if you want the route:

```
[1] Shelf    : Science > A-F > Front (A-C)   (first letter: C)
               Not on this shelf.
               Found in Computing > A-F > Front (A-C) instead.
               Route there? (y/n): y
```

Answer `y` or `yes` to get the route. Any other answer skips it, and you still get the shelf position and copies.

A title that isn't in any category gives:

```
               "Some Title" is not in the catalog.
```

One shelf can't be reached. The path between Aisle 4-3 and Aisle 4-4 is closed for renovation, so Computing books starting W to Z (the back of the S-Z shelf) are found but the route line reads:

```
    Route    : unreachable - a pathway is closed, no open path between Entrance and Aisle 4-4
```

## Browsing a category

Choose 2 and type a category. You get every shelf in it, side by side, with the books in alphabetical order plus their IDs and status:

```
=== Science (sorted by filing title) ===

Shelf A-F
  Front A-C  @ Aisle 2-1
    #   Title                                              ID        Status
    --------------------------------------------------------------------------
    1   A Brief History of Time                            SCI-001   Available
    2   Cosmos                                             SCI-002   Available
  Back  D-F  @ Aisle 3-1
    ...
```

The sort ignores "The", "A" and "An" at the start, the same way libraries file books, so The Double Helix sits under D.

## Seeing the layout

The library is printed as a tree above the menu options. Each category splits into its four shelves, each shelf into a front and a back, and each side shows how many books it has and which aisle stop it faces:

```
Library
+-- Fiction
|   +-- A-F
|   |   +-- Front A-C (2 books) @ Aisle 1-1
|   |   `-- Back  D-F (5 books) @ Aisle 2-1
...
```

Choose 3 to quit.

## The map

There are four aisles with the shelf rows between them. Fiction shelves sit between Aisles 1 and 2, Science between 2 and 3, and Computing between 3 and 4. A shelf's front faces the lower-numbered aisle and its back faces the higher one.

Every category has the same four shelves, in columns 1 to 4 along the aisle:

| Shelf | Front | Back |
|---|---|---|
| A-F | A-C | D-F |
| G-L | G-I | J-L |
| M-R | M-O | P-R |
| S-Z | S-V | W-Z |

You can start from the Entrance, Junction A, Junction B, or any aisle stop from Aisle 1-1 to Aisle 4-4. The first number is the aisle and the second is the column.
