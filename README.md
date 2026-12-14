## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).

## Compiling and running the program

You need JDK 11 or a newer version. The libraries that the project uses are already in the `lib` folder.

Run all the commands from the root folder of the project (the folder that contains `App.java`). To check that the JDK is installed, type:

```
javac -version
```

### Linux

Install the JDK and `make` (Debian, Ubuntu, Kali):

```bash
sudo apt update
sudo apt install default-jdk make
```

Compile the program, then run it:

```bash
make build
make run
```

### macOS

Install the JDK with [Homebrew](https://brew.sh). Then install Apple's command line tools, which include `make`:

```bash
brew install --cask temurin
xcode-select --install
```

Compile the program, then run it:

```bash
make build
make run
```

### Windows

Install the JDK, then close your terminal and open it again:

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
```

Compile the program, then run it (in PowerShell or Command Prompt):

```powershell
javac -encoding UTF-8 -d bin -cp "lib/*" -sourcepath . App.java
java -cp "bin;lib/*" App
```

Do not use the `Makefile` on Windows. Windows does not include `make`, and the file uses `:` to separate the items in the classpath, whereas Windows needs `;`.

### Without `make` (Linux and macOS)

```bash
javac -d bin -cp "lib/*" -sourcepath . App.java
java -cp "bin:lib/*" App
```

> `make run` does not compile the code again. Run `make build` every time you change the code.
