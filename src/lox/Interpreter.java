package lox;

import java.util.ArrayList;
import java.util.List;
import lox.Expr.Binary;
import lox.Expr.Conditional;
import lox.Expr.Grouping;
import lox.Expr.Sequence;
import lox.Expr.Unary;

class Interpreter implements Expr.Visitor<Object> {

  void interpret(Expr expression) {
    try {
      Object value = evaluate(expression);
      System.out.println(stringify(value));
    } catch (RuntimeError error) {
      Lox.runtimeError(error);
    }
  }

  private String stringify(Object object) {
    if (object == null)
      return "nil";

    if (object instanceof Double) {
      String text = object.toString();
      if (text.endsWith(".0")) {
        text = text.substring(0, text.length() - 2);
      }
      return text;
    }
    return object.toString();
  }

  @Override
  public Object visitLiteralExpr(Expr.Literal expr) {
    return expr.value;
  }

  @Override
  public Object visitGroupingExpr(Grouping expr) {
    return evaluate(expr.expression);
  }

  @Override
  public Object visitUnaryExpr(Unary expr) {
    Object right = evaluate(expr.right);

    switch (expr.operator.type) {
    case MINUS:
      return -(double)right;
    case BANG:
      return !isTruthy(right);
    }

    return null;
  }

  @Override
  public Object visitSequenceExpr(Sequence expr) {
    List<Object> values = new ArrayList<>();
    for (Expr e : expr.expressions) {
      values.add(evaluate(e));
    }
    return values;
  }

  @Override
  public Object visitConditionalExpr(Conditional expr) {
    Object condValue = evaluate(expr.condition);

    if (isTruthy(condValue)) {
      return evaluate(expr.trueExpr);
    } else {
      return evaluate(expr.falseExpr);
    }
  }

  @Override
  public Object visitBinaryExpr(Binary expr) {
    Object left = evaluate(expr.left);
    Object right = evaluate(expr.right);

    switch (expr.operator.type) {
    case GREATER:
      checkNumberOperands(expr.operator, left, right);
      return (double)left > (double)right;
    case GREATER_EQUAL:
      checkNumberOperands(expr.operator, left, right);
      return (double)left >= (double)right;
    case LESS:
      checkNumberOperands(expr.operator, left, right);
      return (double)left < (double)right;
    case LESS_EQUAL:
      checkNumberOperands(expr.operator, left, right);
      return (double)left > (double)right;
    case BANG_EQUAL:
      checkNumberOperands(expr.operator, left, right);
      return !isEqual(left, right);
    case EQUAL_EQUAL:
      checkNumberOperands(expr.operator, left, right);
      return isEqual(left, right);
    case MINUS:
      checkNumberOperands(expr.operator, left, right);
      return (double)left - (double)right;
    case SLASH:
      checkNumberOperands(expr.operator, left, right);
      checkNumberZero(expr.operator, right, "Cannot divide by zero.");
      return (double)left / (double)right;
    case STAR:
      checkNumberOperands(expr.operator, left, right);
      return (double)left * (double)right;

    case PLUS:
      if (left instanceof Double && right instanceof Double) {
        return (double)left + (double)right;
      }
      if (left instanceof String && right instanceof String) {
        return (String)left + (String)right;
      }
      if (left instanceof Double || right instanceof Double) {
        return stringify(left) + stringify(right);
      }
      throw new RuntimeError(expr.operator,
                             "Operands must be two numbers or two strings.");
    }

    return null;
  }

  private boolean isEqual(Object a, Object b) {
    if (a == null && b == null)
      return true;
    if (a == null)
      return false;

    return a.equals(b);
  }

  private boolean isTruthy(Object object) {
    if (object == null)
      return false;
    if (object instanceof Boolean)
      return (boolean)object;
    return true;
  }


  private void checkNumberZero(Token operator, Object object, String message) {
    if ((double)object == 0) {
      throw new RuntimeError(operator, message);
    }
  }

  private void checkNumberOperands(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double)
      return;

    throw new RuntimeError(operator, "Operands must be numbers.");
  }

  private Object evaluate(Expr expr) { return expr.accept(this); }
}
