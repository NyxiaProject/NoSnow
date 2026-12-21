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

## Arquitetura do Projeto

```text
nyxiaproject.nosnow
├── server/   

```