package lox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

abstract class Expr {
  interface Visitor<R> {
    R visitBinaryExpr(Binary expr);

    R visitGroupingExpr(Grouping expr);

    R visitLiteralExpr(Literal expr);

    R visitUnaryExpr(Unary expr);

    R visitConditionalExpr(Conditional expr);

    R visitSequenceExpr(Sequence expr);
  }

  static class Binary extends Expr {
    Binary(Expr left, Token operator, Expr right) {
      this.left = left;
      this.operator = operator;
      this.right = right;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitBinaryExpr(this);
    }

    final Expr left;
    final Token operator;
    final Expr right;
  }

  static class Sequence extends Expr {

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitSequenceExpr(this);
    }

    Sequence(Expr expression) {
      this.expressions = new ArrayList<Expr>();
      this.expressions.add(expression);
    }

    public void appendExpression(Expr expr) { this.expressions.add(expr); }

    final List<Expr> expressions;
  }

  static class Conditional extends Expr {
    Conditional(Expr condition, Expr trueExpr, Expr falseExpr) {
      this.condition = condition;
      this.trueExpr = trueExpr;
      this.falseExpr = falseExpr;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitConditionalExpr(this);
    }

    final Expr condition;
    final Expr trueExpr;
    final Expr falseExpr;
  }

  static class Grouping extends Expr {
    Grouping(Expr expression) { this.expression = expression; }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitGroupingExpr(this);
    }

    final Expr expression;
  }

  static class Literal extends Expr {
    Literal(Object value) { this.value = value; }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitLiteralExpr(this);
    }

    final Object value;
  }

  static class Unary extends Expr {
    Unary(Token operator, Expr right) {
      this.operator = operator;
      this.right = right;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitUnaryExpr(this);
    }

    final Token operator;
    final Expr right;
  }

  abstract <R> R accept(Visitor<R> visitor);
}
