import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {Snackbar, SnackbarContent} from "@material-ui/core";
import {FaCheck, FaInfo} from 'react-icons/fa'
import {MdErrorOutline, MdWarning} from "react-icons/all";

export interface AutoSnackbarProps {
    type: 'warning' | 'success' | 'error' | 'info'
    message: string
    open: boolean
    timeout: number
}

interface FullProps extends AutoSnackbarProps {
    callback: any
}

interface SProps {
    icon: JSX.Element
    css: CSSProperties
}

const WARNING: CSSProperties = {
    backgroundColor: 'rgb(255, 152, 0)'
}

const ERROR: CSSProperties = {
    backgroundColor: 'rgb(244, 67, 54)'
}

const SUCCESS: CSSProperties = {
    backgroundColor: 'rgb(76, 175, 80)'
}

const INFO: CSSProperties = {
    backgroundColor: 'rgb(33, 150, 243)'
}

const AutoSnackbar: FC<FullProps> = (props) => {

    const [sprops, setSprops] = useState<SProps>({icon: <FaCheck/>, css: SUCCESS})
    const [message, setMessage] = useState<string>('')
    const [open, setOpen] = useState<boolean>(false)
    const [timeout, setTimeout] = useState<number>(2000)

    useEffect(() => {
        switch (props.type) {
            case "error":
                setSprops({icon: <MdErrorOutline/>, css: ERROR})
                break
            case "info":
                setSprops({icon: <FaInfo/>, css: INFO})
                break
            case "success":
                setSprops({icon: <FaCheck/>, css: SUCCESS})
                break
            case "warning":
                setSprops({icon: <MdWarning/>, css: WARNING})
                break
        }
    }, [props.type])

    useEffect(() => {
        setMessage(props.message)
    }, [props.message])

    useEffect(() => {
        setOpen(props.open)
    }, [props.open])

    useEffect(() => {
        setTimeout(props.timeout)
    }, [props.timeout])

    const close = () => {
        setOpen(false)
        props.callback()
    }

    return (
        <div>
            <Snackbar open={open} anchorOrigin={{vertical: 'bottom', horizontal: 'left'}} autoHideDuration={timeout}
                      onClose={close} onClick={close}>
                <SnackbarContent style={sprops.css} message={
                    <>
                        <span>{sprops.icon}</span>
                        <span>{' ' + message}</span>
                    </>
                }/>
            </Snackbar>
        </div>
    );
}

export default AutoSnackbar;
