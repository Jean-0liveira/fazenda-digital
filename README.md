# 🌾 FazendaDigital

Sistema desktop para gerenciamento de rebanho e produção de leite voltado para pequenos produtores rurais e produtores de gado leiteiro.

O **FazendaDigital** tem como objetivo substituir anotações manuais em cadernos e fornecer uma forma simples, organizada e segura de registrar informações do rebanho, produção de leite e histórico da propriedade.

---

## 👥 Equipe

| Integrante | Função |
|---|---|
| Artur de Sousa Lima | Desenvolvedor Front-end |
| Carlos Rodrigues Nobre | Desenvolvedor Back-end |
| Jean Oliveira dos Santos | Product Owner (PO) |
| Pedro Henrique Pinto Vidal | Desenvolvedor Back-end |
| Sueli Raquel Tavares Silva | Scrum Master |

---

## 🎯 Visão do Produto

> Para pequenos produtores rurais e criadores de gado leiteiro, como produtores da agricultura familiar, que enfrentam dificuldades com desorganização, perda de dados e falta de praticidade no controle do rebanho e da produção diária de leite por meio de anotações em papel ou cadernos, o **FazendaDigital** é uma aplicação desktop para gerenciamento da produção leiteira e controle do rebanho, que permite cadastrar animais, contabilizar a produção de leite e consultar o histórico de produção de forma simples, organizada, segura e acessível durante a rotina no campo.
>
> Diferentemente de cadernos manuais ou planilhas/sistemas complexos que não consideram a realidade rural, o produto oferece uma interface intuitiva focada na facilidade de uso diário, garantindo segurança das informações e suporte prático para a tomada de decisões do produtor.

---

## 🎯 Objetivo do Produto

Desenvolver e entregar, ao final do período acadêmico, uma aplicação funcional que permita ao pequeno produtor:

- Cadastrar e gerenciar seu rebanho;
- Registrar informações dos animais;
- Registrar a produção de leite;
- Consultar o histórico de produção;
- Controlar informações reprodutivas;
- Registrar vendas e custos;
- Obter informações para auxiliar na tomada de decisões.

O sistema busca substituir o uso de cadernos e anotações manuais por uma solução digital simples e organizada.

---

# 🛠️ Tecnologias

O projeto será desenvolvido utilizando:

- **Java 21**
- **JavaFX**
- **FXML**
- **CSS**
- **Maven**
- **JPA / Hibernate**
- **SQLite**
- **Flyway**
- **JUnit**
- **Git**
- **GitHub**

---

# 🏗️ Arquitetura

O projeto seguirá uma arquitetura em camadas, separando interface, regras de negócio, acesso aos dados e persistência.

```text
JavaFX / FXML
      ↓
  Controller
      ↓
   Service
      ↓
  Repository
      ↓
  JPA / Hibernate
      ↓
    SQLite