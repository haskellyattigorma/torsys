
{
  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable"; 

  outputs = { nixpkgs, ... }: let
    system = "x86_64-linux";
    pkgs = import nixpkgs { inherit system; };

    dependencies = with pkgs; [
      jdk21
      gnumake
    ];
  in {
    devShells.${system}.default = pkgs.mkShell {
      packages = dependencies;
    };

    apps.${system}.default = {
      type = "app";
      program = "${pkgs.writeShellApplication {
        name = "torsys";
        runtimeInputs = dependencies;
        text = ''
          make
          java -jar dist/app.jar
        '';
      }}/bin/torsys";
    };
  };
}