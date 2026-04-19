# TC-F03 — Adaugare produs in cos

@functional @cart
Feature: Adaugare produs in cosul de cumparaturi
  Ca utilizator pe emag.ro
  Vreau sa pot adauga un produs in cosul de cumparaturi
  Astfel incat sa pot finaliza o comanda

  Background:
    Given utilizatorul deschide browserul si acceseaza "https://www.emag.ro"
    And utilizatorul asteapta ca pagina sa se incarce complet

  @TC-F03
  Scenario: Adaugarea unui produs disponibil in cos si verificarea cosului
    Given utilizatorul cauta produsul "laptop"
    And utilizatorul selecteaza primul produs din lista de rezultate
    When utilizatorul apasa butonul "Adauga in cos"
    And utilizatorul gestioneaza orice popup aparut
    Then produsul este adaugat cu succes in cos
    And cosul de cumparaturi contine cel putin un produs
    And pretul total din cos este mai mare decat zero

  @TC-F03-negativ
  Scenario: Verificarea cosului gol prin navigare directa
    Given utilizatorul navigheaza direct la cosul de cumparaturi
    Then cosul de cumparaturi este gol sau contine produse din sesiunea anterioara
