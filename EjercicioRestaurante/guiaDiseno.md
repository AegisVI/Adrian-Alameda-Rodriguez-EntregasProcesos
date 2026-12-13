# Guía de diseño del programa del Restaurante Pizzigarro

## ¿Qué hilos y cuántos de cada tipo? ¿Quién los crea y quién espera a quién?

Habrá tres tipos de hilo: Cliente, Pizzero y Bocatero. Habrá un solo Pizzero, un solo Bocatero y tantos Clientes como decida el usuario. Todos los crea el Restaurante, que es la clase principal y la que gestiona cómo funciona el sistema. El Pizzero y el Bocatero trabajan de forma independiente y no esperan a nadie. Los Clientes sí esperan: entre ellos, para cogerse la comida por turno, y a que el pizzero o el bocatero hayan dejado lo que piden. El Restaurante espera a que todos los Clientes hayan terminado y solo entonces cierra.

## ¿Qué variables comparten varios hilos? Para cada una: quién la lee y quién la modifica

El Pizzero y el Bocatero no comparten nada entre ellos, pero el Cliente hace de puente: necesita saber cuántas pizzas y cuántos bocadillos hay para poder cogerlos. Por eso la cantidad de pizzas la modifican el Pizzero, que suma una cada vez que termina una, y los Clientes, que restan las que se llevan. Con los bocadillos pasa lo mismo con el Bocatero. Es decir, el Cliente no solo lee las cantidades, también las cambia al coger comida, y por eso hay que protegerlas.

También se comparten los datos de la caja: pizzas vendidas, bocadillos vendidos y dinero recaudado. Los modifican los Clientes al pagar y el Restaurante los lee al cerrar. Por último, hay un aviso de "restaurante abierto" que cambia el Restaurante cuando cierra y que miran el Pizzero y el Bocatero para saber cuándo parar.

## ¿Cuántos semáforos necesitáis, con qué valor inicial, y qué protege cada uno?

Hacen falta tres, todos con valor inicial 1, para que solo pase uno a la vez. Uno protege el mostrador de las pizzas, otro el mostrador de los bocadillos y el tercero protege la caja. Los dos primeros funcionan por orden de llegada, así los clientes no se cuelan entre ellos. Se separan los mostradores para que alguien que quiere pizza no haga esperar a alguien que quiere un bocadillo.

## Pseudocódigo

```
Restaurante:
    crear Pizzero y Bocatero y ponerlos a trabajar
    crear los Clientes y dejarlos entrar
    esperar a que todos los Clientes terminen
    avisar de que el restaurante cierra
    esperar a que el Pizzero y el Bocatero terminen
    mostrar pizzas vendidas, bocadillos vendidos y dinero recaudado

Pizzero (el Bocatero es igual, con sus pasos y sus tiempos):
    mientras el restaurante esté abierto:
        decir el paso y dormir su tiempo (masa 2s, ingredientes 1s, horno 5s)
        coger el semáforo del mostrador de pizzas
        sumar una pizza
        soltar el semáforo

Cliente:
    elegir al azar pizza o bocadillo, y una cantidad del 1 al 4
    dormir 10 segundos mientras decide
    mientras le falte algo:
        coger el semáforo del mostrador que quiere
        llevarse todo lo que pueda
        soltar el semáforo
        si todavía le falta algo, dormir 10 segundos
    coger el semáforo de la caja
    apuntar lo vendido y el dinero
    soltar el semáforo
    pagar y despedirse
```

## El cliente al que le faltan productos espera 10 segundos. ¿Lo hace antes o después de soltar el mostrador? ¿Qué pasaría en el otro caso?

Lo hace después de soltarlo. Si esperara con el mostrador cogido, el pizzero o el bocatero no podrían dejar nada nuevo, así que al cliente le seguiría faltando comida y el resto de clientes se quedaría esperando detrás de él. Todo se quedaría bloqueado.

## ¿Cómo se entera el pizzero de que el restaurante ha cerrado? ¿Cuándo y quién lo cierra?

Lo cierra el propio Restaurante, y solo cuando ha comprobado que todos los clientes que entraron ya han sido servidos. En ese momento cambia el aviso de "abierto" y despierta al pizzero y al bocatero, que miran ese aviso cada vez que empiezan una pizza o un bocadillo. Así dejan de cocinar sin esperar a terminar lo que tuvieran a medias. No hace falta fijarse en si la cantidad de pizzas baja o no, porque el mostrador podría no bajar aunque todavía haya clientes decidiendo o esperando.