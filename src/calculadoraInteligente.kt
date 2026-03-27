
fun main() {
    val possuiNoveCaracteres = """^.{9,}$""".toRegex(); // Verifica se há pelo menos 9 caracteres
    val possuiTexto = """[a-zA-Z]""".toRegex(); // Verifica se há letras de a-z ou A-Z

    while(true) {
        println("#############################################################");
        println("CALCULADORA INTELIGENTE");
        println("#############################################################");
        println("Digite sua expressão e ela vai fazer o cáculo para você! \n(No mínimo 9 caracteres) \nEx: 5 + 7 * 9 / 2(5-4) * 2")
        println("#############################################################");
        var expressaoMatematica = readln().trim();

        if(possuiNoveCaracteres.containsMatchIn(expressaoMatematica)){
            if(!possuiTexto.containsMatchIn(expressaoMatematica)){
                expressaoMatematica = organizandoExpressao(expressaoMatematica);
                expressaoMatematica = resolverParenteses(expressaoMatematica);
                expressaoMatematica = calcularSemParenteses(expressaoMatematica);
                println("-------------------------------------------------------------");
                println("O resultado da sua expressão é: $expressaoMatematica")
                println("-------------------------------------------------------------");
            } else {
                println("Não é permitido o uso de letras (a-z ou A-Z)")
            }
        } else {
            println("É preciso ter pelo menos 9 caracteres")
        }
    }


}

fun organizandoExpressao(expressaoMatematica: String): String {
    // Removendo espaços internos
    var expressao = expressaoMatematica.replace(Regex("""\s+"""), "")

    // Deixando a multiplicação implicita de forma explícita
    expressao = expressao.replace(Regex("""(\d+)\("""), "$1*(") // O $1 recupera o valor do grupo formado pelo ()
    expressao = expressao.replace(Regex("""\)(\d+)"""), ")*$1"); // O $1 recupera o valor do grupo formado pelo ()
    expressao = expressao.replace(Regex("""\)\("""), ")*(");

    return expressao;
}

fun resolverParenteses(expressaoMatematica: String): String {
    var expressao: String = expressaoMatematica

    // Expressão regular para pegar o parênteses mais interno
    val regexParenteses: Regex = """\([^()]+\)""".toRegex();

    while(regexParenteses.containsMatchIn(expressao)){
        // Pegando expressão com parentêses
        val conteudoComParenteses = regexParenteses.find(expressao)?.value

        // Removendo parentêses
        val conteudoSemParenteses = conteudoComParenteses?.removePrefix("(")?.removeSuffix(")")

        if(conteudoSemParenteses is String) {
            val resultado = calcularSemParenteses(conteudoSemParenteses);
            expressao = expressao.replace(conteudoComParenteses, resultado);
        } else {
            println("Ocorreu um erro!");
            System.out;
        }
    }

    return expressao;
}

fun calcularSemParenteses(conteudoSemParenteses: String): String {
    var expressao = conteudoSemParenteses;

    expressao = resolverMultEDiv(expressao);
    expressao = resolverSomaESub(expressao);

    return expressao;
}

fun resolverMultEDiv(expressaoMatematica: String): String {
    var expressao = expressaoMatematica

    // Regex para pegar o numero1, o operador e o numero2 para fazer as contas
    val regexMultDiv: Regex = """(-?\d+(?:\.\d+)?)([*/])(-?\d+(?:\.\d+)?)""".toRegex();


    while (regexMultDiv.containsMatchIn(expressao)) {
        val match = regexMultDiv.find(expressao)!!

        val n1 = match.groupValues[1].toDouble()
        val operador = match.groupValues[2]
        val n2 = match.groupValues[3].toDouble()

        val resultado = when (operador) {
            "*" -> n1 * n2
            "/" -> n1 / n2
            else -> {
                println("Foi usado um operador inválido! Reinicie o programa.")
                System.out;
            }
        }

        expressao = expressao.replaceRange(match.range, resultado.toString())
    }

    return expressao
}

fun resolverSomaESub(expressao: String): String {
    var expr = expressao

    val regexSomaSub = Regex("""(-?\d+(?:\.\d+)?)([+\-])(-?\d+(?:\.\d+)?)""")

    while (regexSomaSub.containsMatchIn(expr)) {
        val match = regexSomaSub.find(expr)!!

        val n1 = match.groupValues[1].toDouble()
        val operador = match.groupValues[2]
        val n2 = match.groupValues[3].toDouble()

        val resultado = when (operador) {
            "+" -> n1 + n2
            "-" -> n1 - n2
            else -> {
                println("Foi usado um operador inválido! Reinicie o programa.")
                System.out;
            }
        }

        expr = expr.replaceRange(match.range, resultado.toString())
    }

    return expr
}

