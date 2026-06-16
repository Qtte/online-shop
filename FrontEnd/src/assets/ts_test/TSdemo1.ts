//字符串类型
const username = 'itcast'

//数字类型
const password = 123

//布尔类型
const isTrue = false

console.log(username)
console.log(password)
console.log(isTrue)

function printText(s: string,aligment: 'left' | 'center' | 'right'){
    console.log(s,aligment)
}

printText('hello','center')
// printText('hello','aaa')

//定义接口
interface Cat{
    name: string,
    age?: number
}

const c1: Cat = {name:'小白',age:10}
const c2: Cat = {name:'小白'}

// const c3: Cat = {name:'小白',age:10,sex:1}

//定义一个类，使用class关键字
class User{
    name: string;  //指定类中的属性
    constructor(name: string){  //构造方法
        this.name = name
    }

    //方法
    study(){
        console.log(this.name + '正在学习')
    }
}

//使用User类型
const u1 = new User("张三")

//输出类中的属性
console.log(u1.name)

//调用类中的方法
u1.study()

interface Animal{
    name: string
    eat(): void
}

//定义一个类Bird，实现上面的Animal接口
class Bird implements Animal{
    name: string
    constructor(name: string){
        this.name = name
    }
    eat(): void{
        console.log(this.name + 'eat')
    }
}

//创建类型为Bird的对象
const b1 = new Bird('杜鹃')
console.log(b1.name)
b1.eat()

//定义Parrot类，并且继承Bird类
class Parrot extends Bird{
    say(): void{
        console.log(this.name + "say hello")
    }
}

const myParrot =  new Parrot("Polly")
myParrot.eat()
myParrot.say()