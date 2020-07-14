import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import {BadSentiment, Sentiments} from "../../../http/httpTypes";
import {getSentiments, handle} from "../../../http/http";
import './Sentiment.css'
import {
    Button,
    Dialog, DialogActions,
    DialogContent,
    DialogTitle,
    Paper, Switch,
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableRow, TextField
} from "@material-ui/core";
import {AiOutlineMail} from "react-icons/all";

interface IProps extends StateProps, RouteComponentProps<any> {
    display: boolean
}

const buttonStyle : CSSProperties = {backgroundColor: '#3e8e41', color: 'white', outline: 'none'}

const Sentiment: FC<IProps> = (props) => {

    const [sentiments, setSentiment] = useState<Sentiments[]>([])
    const [open, setOpen] = useState<boolean>(false)
    const [display, setDisplay] = useState<boolean>(props.display)
    const [cause, setCause] = useState<string>('')
    const [decision, setDecision] = useState<string>('')
    const [ban, setBan] = useState<boolean>(false)

    useEffect(() => {
        setDisplay(props.display)
    }, [props.display])

    useEffect(() => {
        if (props.token !== '' && display) {
            getSentiments(props.token, props.idiom.idiom, props.user, 0, 25).then(
                response => {
                    setSentiment(response.data.content)
                }
            )
        }
    }, [props.token, display])

    const avg = (sents: BadSentiment[]) => {
        let avg = 0
        sents.forEach((s) => avg += s.score)
        return (avg / sents.length).toFixed(3)
    }

    const openModal = () => {
        setOpen(true)
    }

    const closeModal = () => {
        setOpen(false)
        setCause('')
        setDecision('')
        setBan(false)
    }

    const changeCause = (event: any) => {
        setCause(event.target.value)
    }

    const changeDecision = (event: any) => {
        setDecision(event.target.value)
    }

    const changeBan = () => {
        setBan(!ban)
    }

    const submit = () => {
        if(props.token !== '')
            handle(props.token, props.idiom.idiom, {banned: ban, cause: cause, decision: decision, username: props.user}).then(
                response => {
                    closeModal()
                }
            )
    }

    return (
        <>
            <Paper className='sentiments-wrapper'>
                <Table stickyHeader>
                    <TableHead>
                        <TableRow className='sentiments-cells-wrapper'>
                            <TableCell>{props.idiom.sentiment.actions}</TableCell>
                            <TableCell>{props.idiom.sentiment.username}</TableCell>
                            <TableCell>{props.idiom.sentiment.id}</TableCell>
                            <TableCell>{props.idiom.sentiment.average}</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {sentiments.map((s) => (
                            <TableRow className='sentiments-cell-wrapper'>
                                <TableCell onClick={openModal} style={{fontSize: '2vmax', cursor: 'pointer'}}>
                                    <AiOutlineMail/>
                                </TableCell>
                                <TableCell>{s.owner}</TableCell>
                                <TableCell>{s.id}</TableCell>
                                <TableCell>{avg(s.occurrences)}</TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </Paper>
            <Dialog open={open} onClose={closeModal} fullWidth>
                <DialogTitle>{props.idiom.sentiment.decide}</DialogTitle>
                <DialogContent>
                    <p>{props.idiom.sentiment.text}</p>
                    <TextField style={{marginBottom: '2vh'}} label={props.idiom.sentiment.cause} fullWidth onChange={changeCause}/>
                    <TextField style={{marginBottom: '2vh'}} label={props.idiom.sentiment.decision} fullWidth onChange={changeDecision}/>
                    <span>{props.idiom.sentiment.ban}</span>
                    <Switch value={ban} onChange={changeBan}/>
                </DialogContent>
                <DialogActions>
                    <Button style={buttonStyle} onClick={submit}>{props.idiom.sentiment.confirm}</Button>
                    <Button style={buttonStyle} onClick={closeModal}>{props.idiom.sentiment.cancel}</Button>
                </DialogActions>
            </Dialog>
        </>
    )
}

export default connect(stateToProps, dispatchToProps)(Sentiment)
  