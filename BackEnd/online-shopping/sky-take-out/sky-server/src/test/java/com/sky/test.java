package com.sky;

interface FlyBehavior{
    public void fly();
}

abstract class Duck{
    protected FlyBehavior flyBehavior;
    public void fly(){flyBehavior.fly();}
}
public class test {
}
