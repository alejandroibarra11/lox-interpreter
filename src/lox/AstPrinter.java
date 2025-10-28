package lox;

import lox.Expr.Assign;
import lox.Expr.Call;
import lox.Expr.Conditional;
import lox.Expr.Get;
import lox.Expr.Logical;
import lox.Expr.Sequence;
import lox.Expr.Set;
import lox.Expr.Variable;
//implements Expr.Visitor<String>
class AstPrinter implements Expr.Visitor<String> {
  public static void main(String[] args) {
    Expr expression =
        new Expr.Binary(new Expr.Unary(new Token(TokenType.MINUS, "-", null, 1),
                                       new Expr.Literal(123)),
                        new Token(TokenType.STAR, "*", null, 1),
                        new Expr.Grouping(new Expr.Literal(45.67)));

    System.out.println(new AstPrinter().print(expression));
  }


  String print(Expr expr) { return expr.accept(this); }

  @Override
  public String visitCallExpr(Call expr) {
      // TODO Auto-generated method stub
      return null;
  }
  @Override
  public String visitLogicalExpr(Logical expr) {
      // TODO Auto-generated method stub
      return null;
  }

  @Override
  public String visitSetExpr(Set expr) {
      // TODO Auto-generated method stub
      return null;
  }

  @Override
  public String visitGetExpr(Get expr) {
      // TODO Auto-generated method stub
      return null;
  }


  @Override
  public String visitVariableExpr(Variable expr) {
      return parenthesize("variable " + expr.name.lexeme, expr);
  }

  @Override
  public String visitAssignExpr(Assign expr) {
      return parenthesize("assign ", expr);
  }


  @Override
  public String visitConditionalExpr(Expr.Conditional expr) {
    return parenthesize("conditional", expr.condition, expr.trueExpr, expr.falseExpr);
  }

  @Override
  public String visitBinaryExpr(Expr.Binary expr) {
    return parenthesize(expr.operator.lexeme, expr.left, expr.right);
  }

  @Override
  public String visitGroupingExpr(Expr.Grouping expr) {
    return parenthesize("group", expr.expression);
  }

  @Override
  public String visitLiteralExpr(Expr.Literal expr) {
    if (expr.value == null)
      return "nil";
    return expr.value.toString();
  }

  @Override
  public String visitSequenceExpr(Sequence expr) {
    StringBuilder builder = new StringBuilder();

    builder.append("{");
    for (Expr exprS : expr.expressions) {
      builder.append(" ");
      builder.append(exprS.accept(this));
      builder.append(",");
    }

    builder.append("}");

    return builder.toString();
  }

  @Override
  public String visitUnaryExpr(Expr.Unary expr) {
    return parenthesize(expr.operator.lexeme, expr.right);
  }

  private String parenthesize(String name, Expr... exprs) {
    StringBuilder builder = new StringBuilder();

    builder.append("(").append(name);
    for (Expr expr : exprs) {
      builder.append(" ");
      builder.append(expr.accept(this));
    }
    builder.append(")");

    return builder.toString();
  }
}
