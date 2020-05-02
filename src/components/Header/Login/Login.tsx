import React from 'react';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import "./Login.css"

interface IProps extends IdiomProps {

}

const Login = () => {
  return (
    <div>
      Login
    </div>
  );
}
const checkValidity = () =>{
    return (
        <div>

        </div>
    )
}

export default connect(idiomToProps)(Login);
