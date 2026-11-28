package employee;
import department.Department;
public abstract class Employee{
    protected int employeeID;
    protected int age;
    protected String fullname;
    protected Department department;
    protected String postion;

    public Employee( int id, String name, int age, Department dept, String pos )
    {   if (id<=0)throw new IllegalArgumentException("the id must be greater than zero");
        this.employeeID=id;
        if (name==null || name.isBlank())
            throw new IllegalArgumentException("there must be a name");
        this.fullname=name;
        if (age<18) throw new IllegalArgumentException("the employee age can't be lower than 18");
        this.age=age;
        if  (dept==null) throw new IllegalArgumentException("the department can't be null");
        this.department=dept;
        if (pos==null || pos.isBlank())
            throw new IllegalArgumentException("the position can't be empty");
        this.postion=pos;
    }
    //getters
    public int getEmployeeID()
    {
        return employeeID;
    }
    public int getAge()
    {return age;}
    public String getFullname()
    {return fullname;}
    public String getPostion()
    {return postion;}
    public Department getDepartment()
    {return department;}

    //setters
    public void setAge(int age)
    {   if (age<18) throw new IllegalArgumentException("the employee age can't be lower than 18");
        this.age=age;
    }
    public void setDepartment(Department dept){ 
        this.department=dept;
    }
    public void setPostion(String postion)
    {   if (postion==null || postion.isBlank())
            throw new IllegalArgumentException("the position can't be empty");
        this.postion=postion;
    }


    //calculate salary
    public abstract double calculatesalary();
    public abstract String getEmployeeType();
    public String toString()
    {
        return "name: "+fullname+"\n"+
                "age: "+age+"\n"+
                "ID"+employeeID+"\n"+
                "department"+department+"\n"+
                "postion"+postion;
    }
}
