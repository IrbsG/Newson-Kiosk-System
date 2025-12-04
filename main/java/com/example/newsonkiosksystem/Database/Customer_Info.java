package com.example.newsonkiosksystem.Database;

public class Customer_Info {

    public static class Customer {

        private String Name;
        private String Address;
        private int Contact;

        public Customer(String name, String address,  int contact){
            this.Name = name;
            this.Address = address;
            this.Contact= contact;
        }
        public String getFname(){
            return Name;
        }

        public String getLname() {
            return Address;
        }

        public int getContact() {
            return Contact;
        }

        public Customer(){
        }


    }
}
