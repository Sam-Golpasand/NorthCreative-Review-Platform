# HELLO GOYSSSS

Det her er sam. Her er vores projekt. Det er bygget op i 2 dele, frontend og backend. Vores backend er springboot og vi bruger jdbc som vores database (så intet findbyid() lort. Kun pure SQL).

Måden man kører programmerne er ved at man først skriver 

```
mvn spring-boot:run
```

Du skal være sikker på at din terminal er i root working directory. Så den burde slutte på editingplatform/

Så åbner i en ny terminal og går ing i frontend/ folderen. Der skriver i:

```
pnpm run dev
```

**NOTE:** husk at kør `pnpm` i før så i har dependencies installeret

Det vil køre frontend react serveren på port 5173. Hvis I nu går ind i linked burde ping apien køre. 

En note om javascript (typescript faktisk). det kan være ret frustrende at bruge typescript til at starte med men wow det ville være upraktisk at lave det i javascript. Derfor hvis i får nogle compile fejl så spørg ai om der er nogle type errors. Vi skal dog have et godt documenteret endpoint api docs hvor vi viser hvilke endpoints der er osv. Det gør man i et sepperat .ts file, men det skal jeg nok få sat op. ift styling i react bruger vi tailwind som er et slags css alternative der virker med classes i stedet for individuelle css attributes. Det får jeg også sat op. Det skal nok blive godt.

SQL databasen bliver enten et SQLite database eller mariadb. Det er **ikke** sat op endnu men det skal vi nok få gjort. 