# NyxiaProject — NoSnow

Repositório oficial dos sistemas e modificações desenvolvidos para o servidor **Nyxia SMP**.

## Sobre o NoSnow

**NoSnow** é um mod que remove toda neve e gelo que os mods natalino deixam, removendo blocos como layer de neve e gelo pelo mundo

### Princípios do Projeto

* **Serverside**: roda totalmente no lado do servidor
* **NoGriefing**: atua somente em locais nao frio evitando griefing
* **Simplicidade**: sem muita complicação no codigo

---

## Funcionalidades

- Verifica a chunk que o jogador esta, se clima >=0:
	- remove layers de neve a cada layer
	- derrete gelo
- configurações
	- configurar regra de clima
	- modo ligado ou desligado
	- ticks para remover layer
---
# Comandos
* **/nosnow status**: vê o status atual de configurações
* **/nosnow enable**: ativa a varredura
* **/nosnow disable**: desativa a varredura
* **/nosnow reload**: recarrega as configurações arquivo `config/nosnow.json`

# Instalação do mod
1. baixe e coloque o mod em `mods`
2. execute o servidor
3. abra o arquivo `config/nosnow.json`
4. edite a propriedade `enabled` `false` para `true`
5. salve o arquivo e execute no jogo `/nosnow reload` para aplicar as configurações

## Arquitetura do Projeto

```text
nyxiaproject.nosnow
├── server/   

```