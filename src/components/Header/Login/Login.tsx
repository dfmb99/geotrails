import React from 'react';
import {connect} from "react-redux";
import {IdiomProps, idiomToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import "./Login.css"

interface IProps extends RouteComponentProps<any>, IdiomProps {

}

const Login = () => {
  return (
    <div>
      Login
    </div>
  );
}

export default connect(idiomToProps)(Login);
