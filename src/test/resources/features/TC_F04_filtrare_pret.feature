# TC-F04 — Filtrare produse dupa interval de pret

@functional @filter
Feature: Filtrare produse dupa interval de pret
  Ca utilizator pe emag.ro
  Vreau sa pot filtra produsele dupa un interval de pret
  Astfel incat sa vad doar produsele din bugetul meu

  Background:
    Given utilizatorul deschide browserul si acceseaza "https://www.emag.ro"
    And utilizatorul asteapta ca pagina sa se incarce complet

  @TC-F04
  Scenario Outline: Filtrare produse cu interval de pret valid
    Given utilizatorul navigheaza la categoria "<categorie>"
    When utilizatorul aplica filtrul de pret minim "<pret_min>" si maxim "<pret_max>"
    And utilizatorul asteapta ca rezultatele sa se actualizeze
    Then toate produsele afisate au pretul intre <pret_min> si <pret_max> RON
    And numarul de produse afisate este mai mare decat zero

    Examples:
      | categorie                                  | pret_min | pret_max |
      | https://www.emag.ro/laptopuri/c            | 1000     | 3000     |
      | https://www.emag.ro/telefoane-mobile/c     | 500      | 2000     |

  @TC-F04-sortare
  Scenario: Verificare sortare produse dupa pret crescator
    Given utilizatorul navigheaza la categoria "https://www.emag.ro/laptopuri/c"
    When utilizatorul sorteaza produsele dupa "Pret crescator"
    Then primul produs afisat are pretul mai mic sau egal cu al doilea produs
