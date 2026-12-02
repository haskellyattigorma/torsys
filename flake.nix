
{
  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs = { self, nixpkgs, ... }:
  let
    system = "x86_64-linux";
    pkgs = import nixpkgs { inherit system; };

    javaFxLib = "${pkgs.openjfx}/modules";

    dependencies = with pkgs; [
      jdk21
      openjfx
      gnumake
    ];

    package = pkgs.stdenv.mkDerivation {
      pname = "torsys";
      version = "1.0.0";
      src = self;
      nativeBuildInputs = with pkgs; [ jdk21 gnumake ];
      buildInputs = [ pkgs.openjfx ];

      buildPhase = ''
        runHook preBuild
        export JAVA_FX_LIB="${javaFxLib}"
        make clean all
        runHook postBuild
      '';

      installPhase = ''
        runHook preInstall
        install -Dm644 dist/app.jar "$out/share/torsys/app.jar"
        runHook postInstall
      '';
    };

    app = pkgs.writeShellApplication {
      name = "torsys";
      runtimeInputs = with pkgs; [ jdk21 ];

      text = ''
        exec java \
          -Djava.library.path="${pkgs.openjfx}/modules_libs/javafx.graphics:${pkgs.openjfx}/modules_libs/javafx.base" \
          -cp "${package}/share/torsys/app.jar:${javaFxLib}/javafx.base:${javaFxLib}/javafx.graphics:${javaFxLib}/javafx.controls" \
          Main "$@"
      '';
    };

  in {
    devShells.${system}.default = pkgs.mkShell {
      packages = dependencies;
      JAVA_FX_LIB = javaFxLib;
    };

    packages.${system}.default = package;

    apps.${system}.default = {
      type = "app";
      program = "${app}/bin/torsys";
    };
  };
}
