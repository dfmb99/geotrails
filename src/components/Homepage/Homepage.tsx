import React, {FC} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import {Button} from "@material-ui/core";
import './Homepage.css'
import MapOutlinedIcon from '@material-ui/icons/MapOutlined';

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage : FC<IProps> = (props) => {
  return (
    <div className="homepage-wrapper">
        <Button onClick={() => props.history.push('/endpoints')}>Endpoints</Button>
        <Button onClick={() => props.history.push('/types')}>Types</Button>
        <Button onClick={() => props.history.push('/map')}><MapOutlinedIcon/> Map</Button>
    </div>
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
