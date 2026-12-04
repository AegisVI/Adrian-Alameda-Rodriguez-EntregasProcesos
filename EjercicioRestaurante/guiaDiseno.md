# Guía de diseño del programa del Restaurante Pizzigarro

## ¿Qué hilos y cuántos de cada tipo? ¿Quién los crea y quién espera a quién espera a quién?

Habrá tres hilos, Cliente, Pizzero y Bocatero. Todos ellos se implementan en el Restaurante, que será la clase principal y la que gestiona cómo funciona el sistema. El Cliente tiene que esperar a que sus pedidos estén hechos, y el pizzero y el bocatero realizan sus tareas de forma independiente sin esperar a nadie.

## ¿Qué variables comparten varios hilos? Para cada una: quién la lee y quién la modifica

Hay un hilo de que "que hace de puente" entre el pizzero y el bocatero, que es el Cliente. Ni Pizzero ni Bocatero comparten ninguna variable porque no se necesitan entre ellos, pero el Cliente sí necesita saber qué cantidad de pizzas y qué cantidad de bocatas hay para poder pedir y recoger. Por lo que el Cliente leería CantidadPizzas de Pizzero y CantidadBocatas de Bocatero, siendo cada uno de estos oficios los que modifican dichas cantidades, el Cliente solo las lee.

## ¿Cuántos semáforos necesitáis, con qué valor inicial, y qué protege cada uno?

Uno que gestione el flujo de clientes. Pizzero y Bocatero funcionan de forma independiente y constantemente hasta que no haya clientes en el restaurante, el semáforo gestiona a estos últimos para evitar que "se cuelen" entre ellos.

## Pseudocódigo


## El cliente al que le faltan productos espera 10 segundos. ¿Lo hace antes o después de soltar el mostrador? ¿Qué pasaría en el otro caso?

Lo haría después de soltarlo, ya que si no lo hace no podrían entrar pizzas o bocatas al no haber terminado el proceso, por lo que podría quedarse bloqueado al no dejar entrar dichos ítems.

## ¿Cómo se entera el pizzero de que el restaurante ha cerrado? ¿Cuándo y quién lo cierra?

El pizzero se enteraría al ver que la cantidad de pizzas no baja, eso significaría que el flujo de clientes ha cesado y, por tanto, el restaurante puede cerrar. El restaurante se cierra a sí mismo cuando, después de esperar un tiempo a que el flujo de clientes haya cesado, confirma que puede hacerlo.