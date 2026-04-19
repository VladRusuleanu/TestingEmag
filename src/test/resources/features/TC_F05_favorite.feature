# TC-F05 — Adaugare produs la Favorite
# Testare functionala automatizata | emag.ro | Selenium + Cucumber
#
# Nota: verificarea listei de Favorite necesita autentificare in cont.
# Testul de fata verifica doar ca actiunea de adaugare la favorite
# functioneaza fara erori pentru un utilizator neautentificat.

@functional @favorites
Feature: Adaugare produs la lista de Favorite
  Ca utilizator pe emag.ro
  Vreau sa pot salva produse in lista de Favorite
  Astfel incat sa le gasesc usor mai tarziu

  Background:
    Given utilizatorul deschide browserul si acceseaza "https://www.emag.ro"
    And utilizatorul asteapta ca pagina sa se incarce complet

  @TC-F05
  Scenario: Adaugare produs la favorite si verificare iconita
    Given utilizatorul cauta produsul "laptop"
    And utilizatorul selecteaza primul produs din lista de rezultate
    When utilizatorul apasa butonul de Favorite de pe pagina produsului
    Then produsul este salvat in lista de favorite
    And iconita de favorit devine activa pe pagina produsului
