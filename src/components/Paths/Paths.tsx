import React, {FC} from 'react';
import "./Paths.css";
import {Button} from "@material-ui/core";
import MapOutlinedIcon from "@material-ui/icons/MapOutlined";
import { IdiomProps, idiomToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";


interface IProps extends RouteComponentProps<any>,IdiomProps {

}
const Paths : FC<IProps> = (props) => {
  return (
    <div className = "pathsPage-wrapper">
        <Button onClick={() => props.history.push('/map')}><MapOutlinedIcon/> {props.idiom.path.newPath}</Button>
    </div>
  );
}

export default connect(idiomToProps)(Paths);
  