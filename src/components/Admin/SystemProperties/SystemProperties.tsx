import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {getProperties} from "../../../http/http";
import './SystemProperties.css'
import {TextField} from "@material-ui/core";

interface IProps extends StateProps {
}

const SystemProperties: FC<IProps> = (props) => {

    const [properties, setProperties] = useState()

    useEffect(() => {
        if(props.token !== '')
            getProperties(props.token, props.idiom.idiom).then(
                response => {
                    setProperties(response.data)
                }
            )
    }, [props.token])

    return (
        <div className='properties-wrapper'>
            <TextField label={'ola'} className='textFields-wrapper' fullWidth></TextField>
        </div>
    );
}

export default connect(stateToProps)(SystemProperties)
  