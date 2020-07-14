import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {changeProperties, getProperties} from "../../../http/http";
import './SystemProperties.css'
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogContentText,
    DialogTitle,
    TextField
} from "@material-ui/core";
import ReactJson from "react-json-view";

interface IProps extends StateProps {
    display: boolean
}

const SystemProperties: FC<IProps> = (props) => {

    const [properties, setProperties] = useState()
    const [show, setShow] = useState<boolean>(false)
    const [display, setDisplay] = useState<boolean>(props.display)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    useEffect(() => {
        if (props.token !== '' && display)
            getProperties(props.token, props.idiom.idiom).then(
                response => {
                    setProperties(response.data)
                }
            )
    }, [props.token, display])

    const handleChange = (event: any) => {
        event.preventDefault()
        event.stopPropagation()
        let props = properties.properties
        props.expiration = event.target.value
        setProperties({...properties, properties: props})
    }

    const handleChangeAndroid = (event: any) => {
        let props = properties.properties
        props.androidExpiration = event.target.value
        setProperties({...properties, properties: props})
    }

    const editPt = (event: any) => {
        setProperties({...properties, pt: event.new_value})
    }

    const editEn = (event: any) => {
        setProperties({...properties, en: event.new_value})
    }

    const click = () => {
        changeProperties(props.token, props.idiom.idiom, properties).then(
            response => {
                console.log(response)
            }
        )
        setShow(true)
    }

    const close = () => {
        setShow(false)
    }

    return (
        <div className='properties-wrapper'>
            {properties !== undefined &&
            <>
                <div className='properties-flex-wrapper'>
                    <p className='span-wrapper'>{props.idiom.properties.expiration}</p>
                    <TextField onChange={handleChange} type='number' value={properties.properties.expiration}/>
                    <p className='span-wrapper'>{props.idiom.properties.androidExpiration}</p>
                    <TextField onChange={handleChangeAndroid} type='number'
                               value={properties.properties.androidExpiration}/>
                </div>
                <div className='properties-json-wrapper'>
                    <p className='properties-type-intro'>{props.idiom.properties.ptJson}</p>
                    <ReactJson displayDataTypes={false} onEdit={editPt} theme="hopscotch" iconStyle="triangle"
                               src={properties.pt}/>
                    <p className='properties-type-intro'>{props.idiom.properties.enJson}</p>
                    <ReactJson displayDataTypes={false} onEdit={editEn} theme="hopscotch" iconStyle="triangle"
                               src={properties.en}/>
                </div>
                <Button onClick={click} className='properties-confirm-button'>{props.idiom.properties.save}</Button>
            </>
            }
            <Dialog open={show} onClose={close}>
                <DialogTitle>{props.idiom.properties.dialogTitle}</DialogTitle>
                <DialogContent>
                    <DialogContentText>{props.idiom.properties.dialogText}</DialogContentText>
                </DialogContent>
                <DialogActions>
                    <Button style={{backgroundColor: '#3e8e41', color: 'white', outline: 'none'}}
                            onClick={close}>{props.idiom.properties.understood}</Button>
                </DialogActions>
            </Dialog>
        </div>
    )
}

export default connect(stateToProps)(SystemProperties)
  