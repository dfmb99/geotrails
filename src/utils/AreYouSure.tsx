import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {Button, Dialog, DialogActions, DialogContent, DialogContentText} from "@material-ui/core";

interface IProps {
    open: boolean
    message: string
    yes: string
    no: string
    callback: Function
}

const messageStyle : CSSProperties = {
    fontSize: 'larger',
    fontWeight: 'bold',
    color: 'gray'
}

const yesStyle : CSSProperties = {
    fontWeight: 'bold',
    backgroundColor: '#3e8e41',
    width: '30%',
    outline: 'none',
    color: 'white'
}

const noStyle : CSSProperties = {
    fontWeight: 'bold',
    backgroundColor: 'red',
    width: '30%',
    outline: 'none',
    color: 'white'
}

const AreYouSure: FC<IProps> = (props) => {

    const [open, setOpen] = useState<boolean>(props.open)

    useEffect(() => {
        setOpen(props.open)
    }, [props.open])

    const close = (sure: boolean) => {
        setOpen(false)
        props.callback(sure)
    }

    return (
        <Dialog open={open} onClose={() => close(false)}>
            <DialogContent>
                <DialogContentText style={messageStyle}>{props.message}</DialogContentText>
            </DialogContent>
            <DialogActions>
                <Button style={yesStyle} onClick={() => close(true)}>{props.yes}</Button>
                <Button style={noStyle} onClick={() => close(false)}>{props.no}</Button>
            </DialogActions>
        </Dialog>
    )
}

export default AreYouSure
  